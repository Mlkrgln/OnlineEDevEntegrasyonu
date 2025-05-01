package org.entegrasyon.repository;

import org.entegrasyon.Enum.AdinaIslemYapilanTur;
import org.entegrasyon.Enum.Database;
import org.entegrasyon.config.DatabaseConfig;
import org.entegrasyon.model.request.SicilBilgisiSorgulamaGDTO;
import org.entegrasyon.model.response.AdresBilgisiDTO;
import org.entegrasyon.model.response.SicilBilgisiDTO;
import org.entegrasyon.model.response.SicilSorgulamaCDTO;
import org.entegrasyon.model.response.TelefonBilgisiDTO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SicilBilgisiSorgulaRepository {

    // Log4j2 Logger Tanımı
    private static final Logger logger = LogManager.getLogger(SicilBilgisiSorgulaRepository.class);

    public SicilSorgulamaCDTO sicilSorgula(SicilBilgisiSorgulamaGDTO sicilKisi) {
        SicilSorgulamaCDTO result = new SicilSorgulamaCDTO();

        logger.info("Başlangıç: Sicil bilgisi sorgulama");

        // 0002 - Hatalı Parametre Kontrolü
        if (sicilKisi == null || sicilKisi.getTcKimlikNo() == null || sicilKisi.getTcKimlikNo().trim().isEmpty()) {
            logger.warn("Hatalı parametre: TC Kimlik No eksik veya hatalı.");
            result.setSonucKodu("0002");
            result.setSonucAciklamasi("Hatalı Parametre: TC Kimlik No eksik veya hatalı.");
            return result;
        }

        try (Connection connection = DatabaseConfig.getConnection(Database.GENEL_TAHAKKUK)) {

            // İşlem türünü doğrudan enum olarak alıyoruz (DTO metodu enum döndürüyor)
            AdinaIslemYapilanTur tur = sicilKisi.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur();  // artık String değil enum dönüyor
            boolean isGercek = (tur == AdinaIslemYapilanTur.GERCEK);

            // 1. SicilNo sorgulama
            logger.info("Sicil numarası sorgulama için TC Kimlik No: {}", sicilKisi.getTcKimlikNo());
            String sicilNo = querySicilNo(connection, sicilKisi, isGercek);
            if (sicilNo == null || sicilNo.trim().isEmpty()) {
                logger.warn("Sicil numarası bulunamadı.");
                result.setSonucKodu("0003");
                result.setSonucAciklamasi("Sicil numarası bulunamadı.");
                return result;
            }

            // 2. Sicil detay bilgisi sorgulama
            logger.info("Sicil detay bilgileri sorgulama için Sicil No: {}", sicilNo);
            SicilBilgisiDTO sicilDto = querySicilDetails(connection, sicilNo);
            if (sicilDto == null) {
                logger.warn("Sicil bilgilerine ulaşılamadı.");
                result.setSonucKodu("0005");
                result.setSonucAciklamasi("Sicil bilgilerine ulaşılamadı.");
                return result;
            }

            // 3. Başarılı sonuç
            logger.info("İşlem başarılı. Sicil bilgileri bulundu.");
            result.setSonucKodu("0000");
            result.setSonucAciklamasi("İşlem Başarılı");
            // Java 8 için:
            result.setSicilListesi(Collections.singletonList(sicilDto));

        } catch (SQLException e) {
            logger.error("Veritabanı hatası: {}", e.getMessage(), e);
            result.setSonucKodu("0004");
            result.setSonucAciklamasi("Veritabanı hatası: " + e.getMessage());
        }

        return result;
    }

    private String querySicilNo(Connection conn, SicilBilgisiSorgulamaGDTO dto, boolean isGercek) throws SQLException {
        logger.info("Sicil No sorgulama SQL sorgusu çalıştırılıyor.");

        StringBuilder sql = new StringBuilder(
                "SELECT s.SicilNo " +
                        "FROM [GenelTahakkuk].[dbo].[Sicil] s " +
                        "JOIN [GenelTahakkuk].[dbo].[TAbone] a ON s.TC_Kimlik = a.TC " +
                        "WHERE s.TC_Kimlik = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(dto.getTcKimlikNo());

        if (isGercek) {
            sql.append(" AND a.Adi = ? AND a.Soyadi = ?");
            params.add(dto.getAdinaIslemYapilanBilgileriDTO()
                    .getAdinaIslemYapilanDTO()
                    .getAdinaIslemYapilanGercekKisiBilgileri()
                    .getAdinaIslemYapilanAdi());
            params.add(dto.getAdinaIslemYapilanBilgileriDTO()
                    .getAdinaIslemYapilanDTO()
                    .getAdinaIslemYapilanGercekKisiBilgileri()
                    .getAdinaIslemYapilanSoyadi());
        }

        logger.debug("Sorgu: {}", sql.toString());
        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String sicilNo = rs.getString("SicilNo");
                    logger.info("Sicil No bulundu: {}", sicilNo);
                    return sicilNo;
                }
            }
        }

        logger.warn("Sicil No bulunamadı.");
        return null;
    }

    private SicilBilgisiDTO querySicilDetails(Connection conn, String sicilNo) throws SQLException {
        logger.info("Sicil detayları sorgulanıyor: Sicil No {}", sicilNo);

        String query = "SELECT SicilNo, Adi, Soyadi, BabaAdi, AnaAdi, DogumTarihi, EPostaNo, Aciklama,CepTelefon,EKapi_No,EMahalle FROM [GenelTahakkuk].[dbo].[Sicil] WHERE SicilNo = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, sicilNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    logger.warn("Sicil detayları bulunamadı.");
                    return null;
                }
                SicilBilgisiDTO dto = new SicilBilgisiDTO();
                dto.setSicilNo(rs.getString("SicilNo"));
                dto.setAdi(rs.getString("Adi"));
                dto.setSoyadi(rs.getString("Soyadi"));
                dto.setBabaAdi(rs.getString("BabaAdi"));
                dto.setAnaAdi(rs.getString("AnaAdi"));
                dto.setDogumTarihi(rs.getString("DogumTarihi"));
                dto.setEpostaNo(rs.getString("EPostaNo"));
                dto.setAciklama(rs.getString("Aciklama"));
                dto.setAdresListesi(mapAdresList(rs));
                dto.setTelefonListesi(mapTelefonList(rs));

                logger.info("Sicil detayları başarıyla alındı.");
                return dto;
            }
        }
    }

    private List<AdresBilgisiDTO> mapAdresList(ResultSet rs) throws SQLException {
        AdresBilgisiDTO adres = new AdresBilgisiDTO();
        String adresTuru = "";
        adres.setAdresTuru(adresTuru != null ? adresTuru : "Unknown");

        String acikAdres = rs.getString("EMahalle");
        adres.setAcikAdres(acikAdres != null ? acikAdres : "Belirtilmemiş");

        String nviAdresNo = rs.getString("EKapi_No");
        adres.setNVIadresNo(nviAdresNo != null ? nviAdresNo : "0");

        return Collections.singletonList(adres);
    }

//    private List<TelefonBilgisiDTO> mapTelefonList(ResultSet rs) throws SQLException {
//        TelefonBilgisiDTO tel = new TelefonBilgisiDTO();
//
//        String telefonTuru = "";
//        tel.setTelefonTuru(telefonTuru != null ? telefonTuru : "Cep");
//
//        String ulkeKodu = "";
//        tel.setUlkeKodu(ulkeKodu != null ? ulkeKodu : "90");
//
//        tel.setTelefonNo(rs.getString("CepTelefon"));
//
//        return Collections.singletonList(tel);
//    }
private List<TelefonBilgisiDTO> mapTelefonList(ResultSet rs) throws SQLException {
    TelefonBilgisiDTO tel = new TelefonBilgisiDTO();

    // Telefon Türü ve Ülke Kodu için varsayılan değerler
    String telefonTuru = "Cep"; // Default cep telefonu türü
    tel.setTelefonTuru(telefonTuru);

    String ulkeKodu = "90"; // Default Türkiye
    tel.setUlkeKodu(ulkeKodu);

    // Veritabanındaki float değerini alıp düzgün string'e çevirelim
    double floatTelefon = rs.getDouble("CepTelefon");
    String telefonNo = (floatTelefon != 0.0) ? BigDecimal.valueOf(floatTelefon).toPlainString() : "";
    tel.setTelefonNo(telefonNo); // Telefon numarasını set et

    // Tek bir telefon bilgisi içeren liste döndürüyoruz
    return Collections.singletonList(tel);
}


}
