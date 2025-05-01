package org.entegrasyon.utils;

import java.security.Security;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

public class EdevletLogger implements ServletContextListener {

    private static final Logger logger = LogManager.getLogger(EdevletLogger.class);
    private Thread backgroundThread;
    private boolean isRunning = true;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        long startTime = System.currentTimeMillis();  // Başlangıç zamanını al

        logger.info("Uygulama başlatılıyor: {}", sce.getServletContext().getContextPath());

        try {
            // Güvenlik sağlayıcısını ekle
            Security.addProvider(new BouncyCastleProvider());
            logger.info("BouncyCastle güvenlik sağlayıcısı eklendi.");

            // Arka planda çalışan bir thread (örnek)
            backgroundThread = new Thread(() -> {
                while (isRunning) {
                    try {
                        logger.debug("Arka plan thread'i çalışıyor...");
                        Thread.sleep(10000); // 10 saniyede bir log yaz
                    } catch (InterruptedException e) {
                        logger.warn("Arka plan thread'i kesildi.", e);
                        Thread.currentThread().interrupt();
                    }
                }
            });
            backgroundThread.setDaemon(true);
            backgroundThread.start();
            logger.info("Arka plan işlemleri başlatıldı.");

        } catch (Exception e) {
            logger.error("Başlatma sırasında hata oluştu: ", e);
        }

        long endTime = System.currentTimeMillis();  // Bitiş zamanını al
        logger.info("Uygulama başlatma süresi: {} ms", (endTime - startTime));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Uygulama kapatılıyor: {}", sce.getServletContext().getContextPath());

        // Arka plan thread'ini durdur
        try {
            isRunning = false;
            if (backgroundThread != null) {
                backgroundThread.interrupt();
                logger.info("Arka plan thread'i durduruldu.");
            }
        } catch (Exception e) {
            logger.error("Thread durdurulurken hata oluştu: ", e);
        }

        // JDBC sürücülerini temizle
        try {
            ClassLoader cl = sce.getServletContext().getClassLoader();
            Enumeration<Driver> drivers = DriverManager.getDrivers();
            while (drivers.hasMoreElements()) {
                Driver driver = drivers.nextElement();
                if (driver.getClass().getClassLoader() == cl) {
                    DriverManager.deregisterDriver(driver);
                    logger.info("JDBC driver'ı kaldırıldı: {}", driver);
                } else {
                    logger.debug("JDBC driver başka ClassLoader'a ait: {}", driver);
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC driver'ları temizlenirken hata oluştu: ", e);
        }

        logger.info("Uygulama düzgün şekilde kapatıldı.");
    }
}
