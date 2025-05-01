package org.entegrasyon.utils;

import org.apache.cxf.binding.soap.SoapFault;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;

public class SoapFaultHandler extends AbstractPhaseInterceptor<SoapMessage> {

    private static final Logger logger = LoggerFactory.getLogger(SoapFaultHandler.class);

    public SoapFaultHandler() {
        super(Phase.POST_PROTOCOL);  // SOAP mesajı gönderildikten sonra çalışacak
    }

    @Override
    public void handleMessage(SoapMessage message) {
        // Hata kontrolü yapılacak kodu buraya yazın
        if (message.getContent(Exception.class) != null) {
            Exception e = message.getContent(Exception.class);
            if (e instanceof SoapFault) {
                SoapFault fault = (SoapFault) e;

                // SoapFault içeriğine erişim: hata mesajını almak için getFaultString()
                String faultString = fault.getReason();

                // Hata mesajını kontrol et
                if (faultString != null && faultString.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
                    // Tarih formatını kontrol et ve düzelt
                    try {
                        Date date = new SimpleDateFormat("dd.MM.yyyy").parse(faultString);
                        logger.info("SoapFault içeriğinde bulunan geçerli tarih: {}", faultString);
                        // Hata mesajını işleme al
                    } catch (Exception parseException) {
                        logger.error("Tarih formatı hatalı: {}", faultString, parseException);
                    }
                } else {
                    logger.warn("Hatalı SoapFault mesajı alındı: {}", faultString);
                }
            }
        }
    }
}
