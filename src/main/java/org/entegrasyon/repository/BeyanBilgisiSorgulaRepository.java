package org.entegrasyon.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.entegrasyon.Enum.AdinaIslemYapilanTur;
import org.entegrasyon.Enum.Database;
import org.entegrasyon.config.DatabaseConfig;
import org.entegrasyon.model.request.BeyanBilgisiSorgulamaGDTO;
import org.entegrasyon.model.response.BeyanBilgisiDTO;
import org.entegrasyon.model.response.BeyanBilgisiSorgulamaCDTO;
import org.entegrasyon.wsdl.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BeyanBilgisiSorgulaRepository {

    // Log4j2 Logger Tanımı
    private static final Logger logger = LogManager.getLogger(BeyanBilgisiSorgulaRepository.class);

    public BeyanBilgisiSorgulamaCDTO beyanSorgula(BeyanBilgisiSorgulamaGDTO beyanKisi) {
        BeyanBilgisiSorgulamaCDTO result = new BeyanBilgisiSorgulamaCDTO();
        List<BeyanBilgisiDTO> beyanListesi = new ArrayList<>();

        if (beyanKisi == null || isEmpty(beyanKisi.getTcKimlikNo())) {
            logger.warn("Hatalı Parametre: TC Kimlik No eksik veya hatalı.");
            return errorResult(result, "0002", "Hatalı Parametre: TC Kimlik No eksik veya hatalı.");
        }

        try (Connection connection = DatabaseConfig.getConnection(Database.GENEL_TAHAKKUK)) {
            logger.info("Veritabanı bağlantısı sağlandı.");

            String sicilNo = getSicilNo(connection, beyanKisi);
            if (sicilNo == null) {
                logger.warn("Sicil numarası bulunamadı.");
                return errorResult(result, "0003", "Sicil numarası bulunamadı.");
            }

            logger.info("Sicil numarası bulundu: {}", sicilNo);

            beyanListesi.addAll(getBeyanListesi(connection, sicilNo, "ArsaBildirim"));
            beyanListesi.addAll(getBeyanListesi(connection, sicilNo, "BinaBildirim"));
            beyanListesi.addAll(getBeyanListesi(connection, sicilNo, "AraziBildirim"));

        } catch (SQLException e) {
            logger.error("Sistem hatası meydana geldi: {}", e.getMessage(), e);
            return errorResult(result, "0004", "Sistem Hatası: " + e.getMessage());
        }

        if (beyanListesi.isEmpty()) {
            logger.warn("Sorgulanan sicil numarasına ait beyan kaydı bulunamadı.");
            return errorResult(result, "0006", "Sorgulanan sicil numarasına ait beyan kaydı bulunamadı.");
        }

        result.setBelediyeKodu("12345");
        result.setSonucKodu("0000");
        result.setSonucAciklamasi("İşlem Başarılı");
        result.setBeyanListesi(beyanListesi);

        logger.info("Beyan sorgulama işlemi başarıyla tamamlandı. Sonuç: {} beyan kaydı bulundu.", beyanListesi.size());
        return result;
    }

    private String getSicilNo(Connection connection, BeyanBilgisiSorgulamaGDTO beyanKisi) throws SQLException {
        logger.debug("getSicilNo metodu başlatıldı. TC Kimlik No: {}", beyanKisi.getTcKimlikNo());

        AdinaIslemYapilanTur tur = beyanKisi.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur();
        boolean isGercek = (tur == AdinaIslemYapilanTur.GERCEK);

        String query;
        List<Object> params = new ArrayList<>();

        if (isGercek) {
            query = "SELECT s.SicilNo FROM [GenelTahakkuk].[dbo].[Sicil] s " +
                    "JOIN [GenelTahakkuk].[dbo].[TAbone] a ON s.TC_Kimlik = a.TC " +
                    "WHERE s.TC_Kimlik = ? AND a.Adi = ? AND a.Soyadi = ?";
            params.add(beyanKisi.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri().getAdinaIslemYapilanTCKimlikNo());
            params.add(beyanKisi.getAdinaIslemYapilanBilgileriDTO()
                    .getAdinaIslemYapilanDTO()
                    .getAdinaIslemYapilanGercekKisiBilgileri()
                    .getAdinaIslemYapilanAdi());
            params.add(beyanKisi.getAdinaIslemYapilanBilgileriDTO()
                    .getAdinaIslemYapilanDTO()
                    .getAdinaIslemYapilanGercekKisiBilgileri()
                    .getAdinaIslemYapilanSoyadi());
        } else {
            query = "SELECT s.SicilNo FROM [GenelTahakkuk].[dbo].[Sicil] s " +
                    "JOIN [GenelTahakkuk].[dbo].[TAbone] a ON s.TC_Kimlik = a.TC " +
                    "WHERE s.TC_Kimlik = ?";
            params.add(beyanKisi.getTcKimlikNo());
        }

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String sicilNo = rs.getString("SicilNo");
                    logger.debug("Sicil numarası bulundu: {}", sicilNo);
                    return sicilNo;
                }
            }
        }

        logger.warn("Sicil numarası bulunamadı.");
        return null;
    }

    private List<BeyanBilgisiDTO> getBeyanListesi(Connection connection, String sicilNo, String tableName) throws SQLException {
        logger.debug("getBeyanListesi metodu başlatıldı. Sicil No: {}, Tablo: {}", sicilNo, tableName);

        String query;
        switch (tableName) {
            case "ArsaBildirim":
                query = "SELECT Kod,BTarih,Ada,Pafta_No,Parsel,Beyan_Rayic,Arsa_Yuzolcum,Hisse FROM [GenelTahakkuk].[dbo].[ArsaBildirim] WHERE SicilNo = ?";
                break;
            case "BinaBildirim":
                query = "SELECT Kod,BTarih,Ada,Pafta_No,Parsel,Beyan_Rayic,Arsa_Pay_Oran,Arsa_Alani FROM [GenelTahakkuk].[dbo].[BinaBildirim] WHERE SicilNo = ?";
                break;
            case "AraziBildirim":
                query = "SELECT Kod,BTarih,Ada,Pafta_No,Parsel,Beyan_Rayic,Arazi_Olcum,Hisse FROM [GenelTahakkuk].[dbo].[AraziBildirim] WHERE SicilNo = ?";
                break;
            default:
                return Collections.emptyList();
        }

        List<BeyanBilgisiDTO> list = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, sicilNo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BeyanBilgisiDTO dto = new BeyanBilgisiDTO();
                    dto.setBeyanNo(rs.getString("Kod"));
                    dto.setSicilNo(sicilNo);
                    dto.setBeyanTuru(tableName);
                    dto.setBeyanTarih(rs.getString("BTarih"));
                    dto.setAda(rs.getString("Ada"));
                    dto.setPafta(rs.getString("Pafta_No"));
                    dto.setParsel(rs.getString("Parsel"));
                    dto.setRayicBedel(rs.getString("Beyan_Rayic"));

                    if ("ArsaBildirim".equals(tableName)) {
                        dto.setArsaAlani(rs.getString("Arsa_Yuzolcum"));
                        dto.setArsaHisseOran(rs.getString("Hisse"));
                    } else if ("BinaBildirim".equals(tableName)) {
                        dto.setBinaAlani(rs.getString("Arsa_Alani"));
                        dto.setBinaHisseOran(rs.getString("Arsa_Pay_Oran"));
                    } else { // AraziBildirim
                        dto.setArsaAlani(rs.getString("Arazi_Yuzolcum"));
                        dto.setArsaHisseOran(rs.getString("Hisse"));
                    }

                    list.add(dto);
                }
            }
        }

        logger.debug("{} kaydı bulundu.", list.size());
        return list;
    }

    private BeyanBilgisiSorgulamaCDTO errorResult(BeyanBilgisiSorgulamaCDTO res, String code, String msg) {
        res.setSonucKodu(code);
        res.setSonucAciklamasi(msg);
        return res;
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
