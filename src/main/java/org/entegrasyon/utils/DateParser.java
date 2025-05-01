package org.entegrasyon.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DateParser {

    private static final Logger logger = LoggerFactory.getLogger(DateParser.class);

    public static Date parseDate(String dateStr) throws ParseException {
        logger.info("Tarih parsing işlemi başlatıldı. Tarih: {}", dateStr);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
        try {
            Date date = dateFormat.parse(dateStr);
            logger.info("Tarih parsing işlemi başarılı. Sonuç: {}", date);
            return date;
        } catch (ParseException e) {
            logger.error("Tarih parsing hatası. Hatalı tarih formatı: {}", dateStr, e);
            throw e;
        }
    }
}
