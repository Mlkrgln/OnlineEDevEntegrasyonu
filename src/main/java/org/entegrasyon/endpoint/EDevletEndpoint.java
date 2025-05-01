package org.entegrasyon.endpoint;

import org.entegrasyon.repository.BeyanBilgisiSorgulaRepository;
import org.entegrasyon.repository.BorcBilgisiSorgulaRepository;
import org.entegrasyon.repository.SicilBilgisiSorgulaRepository;
import org.entegrasyon.service.EdevletService;
import org.entegrasyon.service.EdevletServiceImpl;
import org.entegrasyon.wsdl.BelediyePortTypeImpl;

import javax.xml.ws.Endpoint;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

public class EDevletEndpoint {

    private static final String SERVICE_URL = "http://Localhost:8080/OnlineEDevletEntegrasyonu/services/OnlineEDevlet";
    private static final Logger logger = LogManager.getLogger(EDevletEndpoint.class);
    private static final String LOG_DIR = "logs";  // Log dizininin sabiti burada tanımlanıyor
    public static void start() {
        // Logs klasörünü kontrol et, yoksa oluştur
        File logDirectory = new File(LOG_DIR);
        if (!logDirectory.exists()) {
            boolean created = logDirectory.mkdirs();
            if (created) {
                logger.info("Log dizini başarıyla oluşturuldu: {}", LOG_DIR);
            } else {
                logger.error("Log dizini oluşturulamadı: {}", LOG_DIR);
            }
        }
        // Repository'leri oluştur
        SicilBilgisiSorgulaRepository sicilRepository = new SicilBilgisiSorgulaRepository();
        BorcBilgisiSorgulaRepository borcRepository = new BorcBilgisiSorgulaRepository();
        BeyanBilgisiSorgulaRepository beyanRepository = new BeyanBilgisiSorgulaRepository();

        // Service katmanını oluştur
        EdevletService edevletService = new EdevletServiceImpl(sicilRepository, borcRepository, beyanRepository);

        // Endpoint implementasyonu
        BelediyePortTypeImpl portImpl = new BelediyePortTypeImpl(edevletService);

        try {
            // CXF Endpoint ile publish et
            Endpoint endpoint = Endpoint.create(SERVICE_URL, portImpl);
            logger.info("SOAP Servisi başarıyla başlatıldı: {}", SERVICE_URL);
        } catch (Exception e) {
            logger.error("SOAP Servisi başlatılırken hata oluştu: {}", e.getMessage());
        }
    }
}
