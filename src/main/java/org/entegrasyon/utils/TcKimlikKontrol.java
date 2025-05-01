package org.entegrasyon.utils;

import org.entegrasyon.Enum.AdinaIslemYapilanTur;
import org.entegrasyon.model.request.*;

public class TcKimlikKontrol {

    public static String validateAndGetTcKimlikNo(SicilBilgisiSorgulamaGDTO sicilDto) {
        return validateAndGetTcKimlikNoForSicil(sicilDto);
    }

    public static String validateAndGetTcKimlikNo(BorcBilgisiSorgulamaGDTO borcDto) {
        return validateAndGetTcKimlikNoForBorc(borcDto);
    }

    public static String validateAndGetTcKimlikNo(BeyanBilgisiSorgulamaGDTO beyanDto) {
        return validateAndGetTcKimlikNoForBeyan(beyanDto);
    }

    // Sicil DTO için doğrulama
    private static String validateAndGetTcKimlikNoForSicil(SicilBilgisiSorgulamaGDTO dto) {
        AdinaIslemYapilanTur islemTuru = dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur();
        if (AdinaIslemYapilanTur.GERCEK.equals(islemTuru)) {
            AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
            if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null) {
                throw new IllegalArgumentException("Gerçek Kişi Bilgileri eksik!");
            }
            return gercekKisi.getAdinaIslemYapilanTCKimlikNo();
        } else if (AdinaIslemYapilanTur.TUZEL.equals(islemTuru)) {
            AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
            if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
            }
            return tuzelKisi.getSicilNumarasi();
        } else {
            throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
        }
    }

    // Borç DTO için doğrulama
    private static String validateAndGetTcKimlikNoForBorc(BorcBilgisiSorgulamaGDTO dto) {
        AdinaIslemYapilanTur islemTuru = dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur();
        if (AdinaIslemYapilanTur.GERCEK.equals(islemTuru)) {
            AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
            if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null) {
                throw new IllegalArgumentException("Gerçek Kişi Bilgileri eksik!");
            }
            return gercekKisi.getAdinaIslemYapilanTCKimlikNo();
        } else if (AdinaIslemYapilanTur.TUZEL.equals(islemTuru)) {
            AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
            if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
            }
            return tuzelKisi.getSicilNumarasi();
        } else {
            throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
        }
    }

    // Beyan DTO için doğrulama
    private static String validateAndGetTcKimlikNoForBeyan(BeyanBilgisiSorgulamaGDTO dto) {
        AdinaIslemYapilanTur islemTuru = dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur();
        if (AdinaIslemYapilanTur.GERCEK.equals(islemTuru)) {
            AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
            if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null) {
                throw new IllegalArgumentException("Gerçek Kişi Bilgileri eksik!");
            }
            return gercekKisi.getAdinaIslemYapilanTCKimlikNo();
        } else if (AdinaIslemYapilanTur.TUZEL.equals(islemTuru)) {
            AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                    dto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
            if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
            }
            return tuzelKisi.getSicilNumarasi();
        } else {
            throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
        }
    }
}