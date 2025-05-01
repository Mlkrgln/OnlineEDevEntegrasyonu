package org.entegrasyon.wsdl;

import javax.jws.WebService;

import org.entegrasyon.repository.BeyanBilgisiSorgulaRepository;
import org.entegrasyon.repository.BorcBilgisiSorgulaRepository;
import org.entegrasyon.repository.SicilBilgisiSorgulaRepository;
import org.entegrasyon.service.EdevletService;
import org.entegrasyon.service.EdevletServiceImpl;


@WebService(endpointInterface = "org.entegrasyon.wsdl.BelediyePortType")
public class BelediyePortTypeImpl implements BelediyePortType {


    private final EdevletService edevletService;

    // PUBLIC PARAMETRESİZ CONSTRUCTOR
    public BelediyePortTypeImpl() {
        SicilBilgisiSorgulaRepository sicilRepo = new SicilBilgisiSorgulaRepository();
        BorcBilgisiSorgulaRepository borcRepo = new BorcBilgisiSorgulaRepository();
        BeyanBilgisiSorgulaRepository beyanRepo = new BeyanBilgisiSorgulaRepository();

        // Varsayılan service implementasyonunu oluşturuyoruz.
        this.edevletService = new EdevletServiceImpl(sicilRepo, borcRepo, beyanRepo);
    }
    public BelediyePortTypeImpl(EdevletService edevletService) {
        this.edevletService = edevletService;
    }

//    @Override
//    public EBeyanSorgulamaCType eBeyanSorgula(EBeyanSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public SosyalYardimBasvuruSorgulamaCType sosyalYardimBasvuruSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public YapilandirmaTurSorgulaCType yapilandirmaTurSorgula(YapilandirmaTurSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public FaaliyetBilgisiCType gunlukFaaliyetSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public TalepEdilecekEgitimKursSorgulaCType talepEdilecekEgitimKursSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public InsaatSinifiSorgulamaCtype ınsaatSinifiSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType basvuruNotEkle(BasvuruNotEkleGType part1) {
//        return null;
//    }
//
//    @Override
//    public RuhsatSorgulamaCType ruhsatSorgula(RuhsatSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KararTarihSorgulaCType encumenKararTarihSorgula(KararTarihSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public EtkinlikBilgisiSorgulaCType etkinlikBilgisiSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public EgitimKursKategoriSorgulaCType egitimKursKategoriSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType bilgilendirmeIstegiYap(BilgilendirmeIstegiYapGType part1) {
//        return null;
//    }
//
//    @Override
//    public SosyalYardimOnBasvuruBilgileriSorgulamaCType sosyalYardimOnBasvuruBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IhaleSorgulamaCType ıhaleSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public OzetBorcBilgileriSorgulamaCType ozetBorcBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public TahsilatSorgulamaCType tahsilatSorgula(TahsilatSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType egitimKursTalepBasvuru(EgitimKursTalepBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public AyarOkuListeCType ayarOkuListe(AyarOkuGType part1) {
//        return null;
//    }
//
//    @Override
//    public MahalleSorgulamaCType mahalleSorgula(MahalleSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KayitliEmlakRayicBelgesiSorgulaCType kayitliEmlakRayicBelgesiSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BarkodluBelgeDogrulaCType kayitliBelgeIndir(KayitliBelgeIndirGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType hayvanSahiplenmeBasvuru(HayvanSahiplenmeBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public MeclisGundemSorgulaCType meclisGundemSorgula(SorguParametreType part1) {
//        return null;
//    }

    @Override
    public SicilSorgulamaCType sicilSorgula(KisiselSorgulamaGType soapInput) {
        return edevletService.sicilSorgula(soapInput);
    }


//    @Override
//    public VefatBilgisiSorgulaCType vefatBilgisiSorgula(VefatBilgisiSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public HalSorgulaCType halSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public HalUrunKategoriSorgulaCType halUrunKategoriSorgula(HalUrunKategoriSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType tasinmazBeyanYap(TasinmazBeyanType part1) {
//        return null;
//    }
//
//    @Override
//    public KararSorgulaCType meclisKararSorgula(KararSorgulaGType part1) {
//        return null;
//    }

    @Override
    public BorcSorgulamaCType borcSorgula(KisiselSorgulamaGType soapInput) {

        return edevletService.borcSorgula(soapInput);
    }


//    @Override
//    public IlanReklamTurCtype ılanReklamTurSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public RuhsatBasvuruSorgulamaCType ruhsatBasvuruSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BasvuruDurumCType basvuruDurumSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public YapilanSosyalYardimBilgileriSorgulamaCType yapilanSosyaYardimBilgileriSorgula(YapilanSosyaYardimBilgileriSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public InsaatTuruSorgulamaCtype ınsaatTuruSorgula(InsaatTuruSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public SuAboneBilgisiCType suAboneSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public YapilandirmaBasvuruSorgulamaCType yapilandirmaBasvuruSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IlanReklamYerCtype ılanReklamYerSorgula(IlanReklamYerSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public UcretTarifesiSorgulaCType ucretTarifesiSorgula(UcretTarifesiSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public EmlakRayicBelgeSorgulaCType emlakRayicBelgeSorgula(EmlakRayicBelgeSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BasvuruYapCType basvuruYap(BasvuruYapGType part1) {
//        return null;
//    }
//
//    @Override
//    public BordroSorgulaCType bordroSorgula(BordroSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public MeclisGundemSorgulaCType encumenGundemSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public KutuphaneUyelikDetaySorgulamaCType kutuphaneUyelikDetaySorgula(KutuphaneUyelikDetaySorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public HayvanResimIndirCType hayvanResimIndir(HayvanResimIndirGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType servisKontrol(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public CTVKullanimAmaciCtype ctvKullanimAmaciSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public IlceBilgisiSorgulamaCType ılceSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public BasvuruDetaySorgulamaCType basvuruDetaySorgula(BasvuruDetaySorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public NikahSalonDurumSorgulaCType nikahSalonDurumSorgula(NikahSalonDurumSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType beyanSil(BeyanSilGType part1) {
//        return null;
//    }
//
//    @Override
//    public EgitimKursBilgileriSorgulaCType egitimKursBilgileriSorgula(EgitimKursBilgileriSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public SuFaturaSorgulamaCType suFaturaSorgula(SuFaturaSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType ılanReklamBeyanYap(IlanReklamBeyanType part1) {
//        return null;
//    }
//
//    @Override
//    public TahakkukSorgulamaCType tahakkukSorgula(TahakkukSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public YapilandirmaBasvuruCType yapilandirmaBasvuru(YapilandirmaBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public KayitliEgitimKursBilgileriCType kayitliEgitimKursBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public InsaatKullanimSekliCtype ınsaatKullanimSekliSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public EgitimKursBasvuruCType egitimKursBasvuru(EgitimKursBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType basvuruyuTekrarAc(BasvuruyuTekrarAcGType part1) {
//        return null;
//    }
//
//    @Override
//    public NikahSorgulaCType nikahSorgula(NikahSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public HizmetSorgulaCType hizmetSorgula(HizmetSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KutuphaneSorgulaCType kutuphaneSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public KutuphaneUyelikBasvuruBilgileriSorgulamaCType kutuphaneUyelikBasvuruBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType kutuphaneUyelikBasvuru(KutuphaneUyelikBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public SosyalYardimOnBasvuruCType sosyalYardimOnBasvuru(SosyalYardimOnBasvuruGType part1) {
//        return null;
//    }
//
//    @Override
//    public SokakCaddeSorgulamaCType sokakCaddeSorgula(SokakCaddeSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BarkodluBelgeDogrulaCType barkodluBelgeDogrula(BarkodluBelgeDogrulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BarinaktakiHayvanSorgulaCType barinaktakiHayvanSorgula(BarinaktakiHayvanSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public AyarOkuCType ayarOku(AyarOkuGType part1) {
//        return null;
//    }
//
//    @Override
//    public BorcSorgulamaCType anonimBorcSorgula2(AnonimBorcSorgulama2GType part1) {
//        return null;
//    }
//
//    @Override
//    public EgitimKursBasvuruBilgileriSorgulamaCType egitimKursBasvuruBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public NikahSalonSorgulaCType nikahSalonSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public BelediyeBilgilendirmeTurSorgulaCType ePostaBilgilendirmeTurleriSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType bilgilendirmeIstegiIptal(KisiselSorgulamaGType part1) {
//        return null;
//    }

    @Override
    public BeyanBilgileriSorgulamaCType beyanBilgisiSorgula(KisiselSorgulamaGType soapInput) {
        // DTO dönüşümü
        return edevletService.beyanSorgula(soapInput);
    }


//    @Override
//    public BordroDonemSorgulaCType bordroDonemSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public CopToplamaBilgisiSorgulaCType copToplamaBilgisiSorgula(CopToplamaBilgisiSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public TasinmazBeyanBilgileriSorgulaCType tasinmazBeyanBilgisiSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public MezarYeriSorgulaCType mezarYeriSorgula(MezarYeriSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public ArsaRayicBedelBilgisiCType arsaRayicBedelSorgula(ArsaRayicBedelBilgisiGType part1) {
//        return null;
//    }
//
//    @Override
//    public AskidakiImarPlaniSorgulaCType askidakiImarPlaniSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public KararTarihSorgulaCType meclisKararTarihSorgula(KararTarihSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public EgitimKursYeriSorgulaCType egitimKursYeriSorgula(EgitimKursYeriSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KatalogTaramaCType katalogTarama(KatalogTaramaGType part1) {
//        return null;
//    }
//
//    @Override
//    public HalUrunBilgisiSorgulaCType halUrunBilgisiSorgula(HalUrunBilgisiSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KararSorgulaCType encumenKararSorgula(KararSorgulaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BorcSorgulamaCType anonimBorcSorgula(AnonimBorcSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BasvuruTipiBilgisiCType basvuruTipiSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public BelediyeMudurlukSorgulaCType belediyeMudurlukSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public ImarBilgisiSorgulamaCType ımarBilgisiSorgula(ImarBilgisiSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public KutuphaneUyelikSorgulamaCType kutuphaneUyelikSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public HayvanSahiplenmeBasvuruBilgileriSorgulaCType hayvanSahiplenmeBasvuruBilgileriSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public NobetciEczaneSorgulamaCType nobetciEczaneSorgula(NobetciEczaneSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public BilgilendirmeIstegiSorgulaCType bilgilendirmeIstegiSorgula(KisiselSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public TahsilatDekontIndirCType tahsilatDekontIndir(TahsilatDekontIndirGType part1) {
//        return null;
//    }
//
//    @Override
//    public MezarlikSorgulaCType mezarlikSorgula(SorguParametreType part1) {
//        return null;
//    }
//
//    @Override
//    public EvrakSorgulamaCType evrakSorgula(EvrakSorgulamaGType part1) {
//        return null;
//    }
//
//    @Override
//    public IslemSonucType cevreTemizlikBeyanYap(CevreTemizlikBeyanType part1) {
//        return null;
//    }
//
//    @Override
//    public BelediyeBilgilendirmeTurSorgulaCType smsBilgilendirmeTurleriSorgula(SorguParametreType part1) {
//        return null;
//    }
}
