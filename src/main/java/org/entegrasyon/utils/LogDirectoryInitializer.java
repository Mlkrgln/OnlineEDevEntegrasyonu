package org.entegrasyon.utils;
import java.io.File;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class LogDirectoryInitializer {

    private static final Logger logger = LogManager.getLogger(LogDirectoryInitializer.class);

    public static void initializeLogDirectory() {
        // Log dizinini belirleyin
        String logDirPath = System.getProperty("log.dir", "logs");  // JVM argümanından veya varsayılan olarak "logs"
        File logDir = new File(logDirPath);

        // Log dizini yoksa oluşturun
        if (!logDir.exists()) {
            boolean created = logDir.mkdirs();
            if (created) {
                logger.info("Log dizini başarıyla oluşturuldu: {}", logDirPath);
            } else {
                logger.error("Log dizini oluşturulamadı: {}", logDirPath);
            }
        } else {
            logger.info("Log dizini zaten mevcut: {}", logDirPath);
        }
    }
}
