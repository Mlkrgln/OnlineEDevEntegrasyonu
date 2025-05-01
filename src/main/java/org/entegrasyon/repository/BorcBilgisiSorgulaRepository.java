package org.entegrasyon.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.entegrasyon.Enum.Database;
import org.entegrasyon.config.DatabaseConfig;
import org.entegrasyon.model.request.BorcBilgisiSorgulamaGDTO;
import org.entegrasyon.model.response.BorcBilgisiDTO;
import org.entegrasyon.model.response.BorcBilgisiSorgulamaCDTO;
import org.entegrasyon.model.response.OzetBorcBilgileriDTO;
import org.entegrasyon.utils.GecikmeFaiziHesaplama;
import org.entegrasyon.model.response.GecikmeFaiziSonucuDto;

import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class BorcBilgisiSorgulaRepository {
    private static final Logger logger = LogManager.getLogger(BorcBilgisiSorgulaRepository.class);

    public BorcBilgisiSorgulamaCDTO borcSorgula(BorcBilgisiSorgulamaGDTO borcKisi) {
        BorcBilgisiSorgulamaCDTO result = new BorcBilgisiSorgulamaCDTO();

        if (borcKisi == null || borcKisi.getTcKimlikNo() == null || borcKisi.getTcKimlikNo().trim().isEmpty()) {
            logger.error("Hatalı Parametre: TC Kimlik No eksik veya hatalı. Parametre: {}", borcKisi);
            result.setSonucKodu("0002");
            result.setSonucAciklamasi("Hatalı Parametre: TC Kimlik No eksik veya hatalı.");
            return result;
        }

        try (Connection connection = DatabaseConfig.getConnection(Database.GENEL_TAHAKKUK)) {
            logger.info("Veritabanına bağlanılıyor.");

            String sicilNo = getSicilNo(connection, borcKisi);
            if (sicilNo == null || sicilNo.trim().isEmpty()) {
                logger.warn("Sicil numarası bulunamadı. TC Kimlik No: {}", borcKisi.getTcKimlikNo());
                result.setSonucKodu("0003");
                result.setSonucAciklamasi("Sicil numarası bulunamadı.");
                return result;
            }

            List<BorcBilgisiDTO> borcListesi = getTahakkukList(connection, sicilNo);
            if (borcListesi == null || borcListesi.isEmpty()) {
                logger.warn("Sicil bilgilerine ulaşılamadı. SicilNo: {}", sicilNo);
                result.setSonucKodu("0005");
                result.setSonucAciklamasi("Sicil bilgilerine ulaşılamadı.");
                return result;
            }

            OzetBorcBilgileriDTO ozet = new OzetBorcBilgileriDTO();
            for (BorcBilgisiDTO borc : borcListesi) {
                if (borc != null) {
                    ozet.setVadesiGecmisToplamBorcTutari(safeBigDecimal(borc.getToplamVadesiGecmisBorc()));
                    ozet.setToplamGecikmeZammiTutari(safeBigDecimal(borc.getToplamGecikmeZammi()));
                    ozet.setVadesiGelmemisBorcTutari(safeBigDecimal(borc.getToplamVadesiGelmemisBorc()));
                    ozet.setToplamBorcTutari(safeBigDecimal(borc.getToplamBorcTutar()));
                }
            }

            result.setOzetBorcBilgisi(ozet);
            result.setBorcListesi(borcListesi);
            result.setSonucKodu("0000");
            result.setSonucAciklamasi("İşlem Başarılı");
            logger.info("İşlem başarıyla tamamlandı.");

        } catch (SQLException e) {
            logger.error("Veritabanı hatası: {}", e.getMessage(), e);
            result.setSonucKodu("0004");
            result.setSonucAciklamasi("Veritabanı hatası: " + e.getMessage());
        }

        return result;
    }

    private String getSicilNo(Connection connection, BorcBilgisiSorgulamaGDTO borcKisi) throws SQLException {
        String sql = "SELECT SicilNo FROM Sicil WHERE TC_Kimlik = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, borcKisi.getTcKimlikNo());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("SicilNo");
                }
            }
        }
        return null;
    }

    private List<BorcBilgisiDTO> getTahakkukList(Connection connection, String sicilNo) throws SQLException {
        List<BorcBilgisiDTO> borcListesi = new ArrayList<>();

        BigDecimal toplamVadesiGecmisBorc = BigDecimal.ZERO;
        BigDecimal toplamGecikmeZammi = BigDecimal.ZERO;
        BigDecimal toplamVadesiGelmemisBorc = BigDecimal.ZERO;
        BigDecimal toplamBorcTutar = BigDecimal.ZERO;

        String query = "SELECT * FROM Tahakkuk WHERE SicilNo = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, sicilNo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BorcBilgisiDTO borc = new BorcBilgisiDTO();
                    borc.setSicilNo(rs.getString("SicilNo"));
                    borc.setTahakkukTarihi(rs.getDate("Thk_Tarih"));
                    borc.setTahakkukNo(rs.getString("Beyan"));
                    borc.setTahakkukAdi(rs.getString("Aciklama"));
                    borc.setSonOdemeTarihi(rs.getDate("SonTarih"));
                    borc.setOdenecekTutar(rs.getBigDecimal("Odeme"));
                    borc.setMsiraNo(rs.getInt("Msira_No"));

                    GecikmeFaiziSonucuDto faiziSonuc = GecikmeFaiziHesaplama.hesaplaGecikmeFaizi(borc);
                    if (faiziSonuc != null) {
                        toplamVadesiGecmisBorc = toplamVadesiGecmisBorc.add(safeBigDecimal(faiziSonuc.getVadesiGecmisBorcTutari()));
                        toplamGecikmeZammi = toplamGecikmeZammi.add(safeBigDecimal(faiziSonuc.getGecikmeZammiTutari()));
                        toplamVadesiGelmemisBorc = toplamVadesiGelmemisBorc.add(safeBigDecimal(faiziSonuc.getVadesiGelmemisBorcTutari()));
                        toplamBorcTutar = toplamBorcTutar.add(safeBigDecimal(faiziSonuc.getBorcTutar()));
                    }
                    borc.setToplamVadesiGelmemisBorc(toplamVadesiGelmemisBorc);
                    borc.setToplamVadesiGecmisBorc(toplamVadesiGecmisBorc);
                    borc.setToplamGecikmeZammi(toplamGecikmeZammi);
                    borc.setToplamBorcTutar(toplamBorcTutar);
                    borc.setBorcDurum(faiziSonuc.getBorcDurumu());

                    borcListesi.add(borc);
                }
            }
        }

        return borcListesi;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
