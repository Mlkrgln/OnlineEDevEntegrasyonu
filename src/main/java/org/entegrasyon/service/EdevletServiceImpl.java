package org.entegrasyon.service;

import org.entegrasyon.mapper.BorcMapper;
import org.entegrasyon.mapper.BeyanMapper;
import org.entegrasyon.mapper.SicilMapper;
import org.entegrasyon.model.request.*;
import org.entegrasyon.model.response.*;
import org.entegrasyon.repository.*;
import org.entegrasyon.wsdl.*;



public class EdevletServiceImpl implements EdevletService {

    private final SicilBilgisiSorgulaRepository sicilRepository;
    private final BorcBilgisiSorgulaRepository borcRepository;
    private final BeyanBilgisiSorgulaRepository beyanRepository;

    public EdevletServiceImpl(SicilBilgisiSorgulaRepository sicilRepository,
                              BorcBilgisiSorgulaRepository borcRepository,
                              BeyanBilgisiSorgulaRepository beyanRepository) {
        this.sicilRepository = sicilRepository;
        this.borcRepository = borcRepository;
        this.beyanRepository = beyanRepository;
    }

    // Genel tcKimlikNo kontrolü ve setleme metodu
    // Ortak metot
    private void checkAndSetKisiBilgileri(Object dto) {
        if (dto instanceof BeyanBilgisiSorgulamaGDTO) {
            BeyanBilgisiSorgulamaGDTO beyanDto = (BeyanBilgisiSorgulamaGDTO) dto;
            if (beyanDto.getAdinaIslemYapilanBilgileriDTO() == null || beyanDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur() == null) {
                throw new IllegalArgumentException("Adına İşlem Yapılan Bilgileri veya İşlem Türü eksik!");
            }
            String islemTuru = beyanDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur().value();

            // Gerçek Kişi için tcKimlikNo, ad, soyad kontrolü
            if ("GERCEK".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                        beyanDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
                if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi TC Kimlik No eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanAdi() == null || gercekKisi.getAdinaIslemYapilanAdi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Adı eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanSoyadi() == null || gercekKisi.getAdinaIslemYapilanSoyadi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Soyadı eksik!");
                }
                // Gerçek kişi için tcKimlikNo'yu BeyanBilgisiSorgulamaGDTO içinde ayarlıyoruz
                beyanDto.setTcKimlikNo(gercekKisi.getAdinaIslemYapilanTCKimlikNo());
            }
            // Tüzel Kişi için sicil numarası kontrolü
            else if ("TUZEL".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                        beyanDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
                if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                    throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
                }
                if (tuzelKisi == null || beyanDto.getTcKimlikNo() == null || beyanDto.getTcKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Tüzel Kişi TC Kimlik No eksik!");
                }
            } else {
                throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
            }

            // Boş olma durumunu kontrol et ve setle
            if (beyanDto.getTcKimlikNo() == null || beyanDto.getTcKimlikNo().isEmpty()) {
                throw new IllegalArgumentException("TC Kimlik No eksik!");
            }
        }

        // Sicil Bilgisi Kontrolü
        else if (dto instanceof SicilBilgisiSorgulamaGDTO) {
            SicilBilgisiSorgulamaGDTO sicilDto = (SicilBilgisiSorgulamaGDTO) dto;
            if (sicilDto.getAdinaIslemYapilanBilgileriDTO() == null || sicilDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur() == null) {
                throw new IllegalArgumentException("Adına İşlem Yapılan Bilgileri veya İşlem Türü eksik!");
            }
            String islemTuru = sicilDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur().value();

            // Gerçek Kişi için tcKimlikNo, ad, soyad kontrolü
            if ("GERCEK".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                        sicilDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
                if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi TC Kimlik No eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanAdi() == null || gercekKisi.getAdinaIslemYapilanAdi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Adı eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanSoyadi() == null || gercekKisi.getAdinaIslemYapilanSoyadi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Soyadı eksik!");
                }
                // Gerçek kişi için tcKimlikNo'yu SicilBilgisiSorgulamaGDTO içinde ayarlıyoruz
                sicilDto.setTcKimlikNo(gercekKisi.getAdinaIslemYapilanTCKimlikNo());
            }
            // Tüzel Kişi için sicil numarası kontrolü
            else if ("TUZEL".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                        sicilDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
                if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                    throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
                }
                if (tuzelKisi == null || sicilDto.getTcKimlikNo() == null || sicilDto.getTcKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Tüzel Kişi TC Kimlik No eksik!");
                }
            } else {
                throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
            }

            // Boş olma durumunu kontrol et ve setle
            if (sicilDto.getTcKimlikNo() == null || sicilDto.getTcKimlikNo().isEmpty()) {
                throw new IllegalArgumentException("TC Kimlik No eksik!");
            }
        }

        // Borç Bilgisi Kontrolü
        else if (dto instanceof BorcBilgisiSorgulamaGDTO) {
            BorcBilgisiSorgulamaGDTO borcDto = (BorcBilgisiSorgulamaGDTO) dto;
            if (borcDto.getAdinaIslemYapilanBilgileriDTO() == null || borcDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur() == null) {
                throw new IllegalArgumentException("Adına İşlem Yapılan Bilgileri veya İşlem Türü eksik!");
            }
            String islemTuru = borcDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanTur().value();

            // Gerçek Kişi için tcKimlikNo, ad, soyad kontrolü
            if ("GERCEK".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanGercekKisiBilgileriDTO gercekKisi =
                        borcDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanGercekKisiBilgileri();
                if (gercekKisi == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo() == null || gercekKisi.getAdinaIslemYapilanTCKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi TC Kimlik No eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanAdi() == null || gercekKisi.getAdinaIslemYapilanAdi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Adı eksik!");
                }
                if (gercekKisi.getAdinaIslemYapilanSoyadi() == null || gercekKisi.getAdinaIslemYapilanSoyadi().isEmpty()) {
                    throw new IllegalArgumentException("Gerçek Kişi Soyadı eksik!");
                }
                // Gerçek kişi için tcKimlikNo'yu BorcBilgisiSorgulamaGDTO içinde ayarlıyoruz
                borcDto.setTcKimlikNo(gercekKisi.getAdinaIslemYapilanTCKimlikNo());
            }
            // Tüzel Kişi için sicil numarası kontrolü
            else if ("TUZEL".equalsIgnoreCase(islemTuru)) {
                AdinaIslemYapilanTuzelKisiBilgileriDTO tuzelKisi =
                        borcDto.getAdinaIslemYapilanBilgileriDTO().getAdinaIslemYapilanDTO().getAdinaIslemYapilanTuzelKisiBilgileri();
                if (tuzelKisi == null || tuzelKisi.getSicilNumarasi() == null) {
                    throw new IllegalArgumentException("Tüzel Kişi Bilgileri eksik!");
                }
                if (tuzelKisi == null || borcDto.getTcKimlikNo() == null || borcDto.getTcKimlikNo().isEmpty()) {
                    throw new IllegalArgumentException("Tüzel Kişi TC Kimlik No eksik!");
                }
            } else {
                throw new IllegalArgumentException("Geçersiz Adına İşlem Yapılan Türü: " + islemTuru);
            }

            // Boş olma durumunu kontrol et ve setle
            if (borcDto.getTcKimlikNo() == null || borcDto.getTcKimlikNo().isEmpty()) {
                throw new IllegalArgumentException("TC Kimlik No eksik!");
            }
        }

        else {
            throw new IllegalArgumentException("Geçersiz DTO türü: " + dto.getClass().getName());
        }
    }


    @Override
    public SicilSorgulamaCType sicilSorgula(KisiselSorgulamaGType soapInput) {
        SicilBilgisiSorgulamaGDTO dto = SicilMapper.INSTANCE.maptoSicilBilgisiSorgulamaGDTO(soapInput);
        checkAndSetKisiBilgileri(dto); // Burada metodu çağırıyoruz

        SicilSorgulamaCDTO internalDto = sicilRepository.sicilSorgula(dto);
        return SicilMapper.INSTANCE.toSicilSorgulamaCType(internalDto);
    }

    @Override
    public BorcSorgulamaCType borcSorgula(KisiselSorgulamaGType soapInput) {
        BorcBilgisiSorgulamaGDTO dto = BorcMapper.INSTANCE.mapToBorcBilgisiSorgulamaGDto(soapInput);
        checkAndSetKisiBilgileri(dto); // Burada metodu çağırıyoruz

        BorcBilgisiSorgulamaCDTO internalDto = borcRepository.borcSorgula(dto);
        return BorcMapper.INSTANCE.toBorcSorgulamaCType(internalDto);
    }

    @Override
    public BeyanBilgileriSorgulamaCType beyanSorgula(KisiselSorgulamaGType soapInput) {
        BeyanBilgisiSorgulamaGDTO dto = BeyanMapper.INSTANCE.mapToBeyanBilgisiSorgulamaGDto(soapInput);
        checkAndSetKisiBilgileri(dto); // Burada metodu çağırıyoruz

        BeyanBilgisiSorgulamaCDTO internalDto = beyanRepository.beyanSorgula(dto);
        return BeyanMapper.INSTANCE.toBeyanBilgileriSorgulamaCType(internalDto);
    }
}
