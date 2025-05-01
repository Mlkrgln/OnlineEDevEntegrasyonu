package org.entegrasyon.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mapstruct.Named;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

// JAXB yardımcı sınıfı
public class JAXBMapperUtil {

    // Log4j2 logger
    private static final Logger logger = LogManager.getLogger(JAXBMapperUtil.class);

    // Tarih formatını JAXB için uygun formata dönüştürme (Date → XMLGregorianCalendar)
    public static JAXBElement<XMLGregorianCalendar> dateToJAXBElement(Date date) {
        try {
            if (date == null) {
                logger.warn("Verilen tarih null. Dönüşüm yapılmadı.");
                return null;
            }
            XMLGregorianCalendar calendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(new SimpleDateFormat("yyyy-MM-dd").format(date));
            return new JAXBElement<>(new QName("date"), XMLGregorianCalendar.class, calendar);
        } catch (Exception e) {
            logger.error("Date → XMLGregorianCalendar dönüşüm hatası.", e);
            return null;
        }
    }

    // XMLGregorianCalendar → Date dönüştürme
    public static Date jaxbElementToDate(JAXBElement<XMLGregorianCalendar> jaxbElement) {
        try {
            if (jaxbElement == null || jaxbElement.getValue() == null) {
                logger.warn("JAXBElement veya değeri null. Dönüşüm yapılmadı.");
                return null;
            }
            return jaxbElement.getValue().toGregorianCalendar().getTime();
        } catch (Exception e) {
            logger.error("XMLGregorianCalendar → Date dönüşüm hatası.", e);
            return null;
        }
    }

    // Enum → String (XML için uygun enum değerini elde etme)
    public static String enumToString(Enum<?> enumVal) {
        if (enumVal != null) {
            return enumVal.name();
        }
        logger.warn("Enum değeri null. Dönüşüm yapılmadı.");
        return null;
    }

    // String → Enum (XML'den gelen stringi enum'a çevirme)
    public static <E extends Enum<E>> E stringToEnum(Class<E> enumClass, String value) {
        if (value == null) {
            logger.warn("Verilen string null, enum dönüşümü yapılamaz.");
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            logger.error("Hatalı enum değeri. Enum türü: {}, Değer: {}", enumClass.getSimpleName(), value, e);
            return null;
        }
    }

    // XML'deki tarih formatını Date olarak işleme
    public static Date xmlDateToDate(String xmlDate) {
        try {
            if (xmlDate == null) {
                logger.warn("Verilen XML tarihi null. Dönüşüm yapılmadı.");
                return null;
            }
            return new SimpleDateFormat("yyyy-MM-dd").parse(xmlDate);
        } catch (Exception e) {
            logger.error("XML tarihi Date'e dönüştürme hatası. XML Tarihi: {}", xmlDate, e);
            return null;
        }
    }

    // List of elements -> XML List dönüşümü (JAXB ile işlem yapmak için kullanılır)
    @XmlElementWrapper(name = "elements")
    @XmlElement(name = "element")
    public static <T> List<T> toXmlList(List<T> list) {
        return list;
    }

    // String → JAXBElement<String> dönüşümü
    @Named("stringToJAXBElement") // Ensure correct annotation
    public static JAXBElement<String> stringToJAXBElement(String value) {
        try {
            if (value == null) {
                logger.warn("Verilen string null. Dönüşüm yapılmadı.");
                return null;
            }
            return new JAXBElement<>(new QName("namespace", "localPart"), String.class, value);
        } catch (Exception e) {
            logger.error("String → JAXBElement dönüşüm hatası. Değer: {}", value, e);
            return null;
        }
    }

    // JAXBElement<String> → String dönüşümü
    @Named("stringFromJAXBElement") // Bu metodu @Named ile işaretliyoruz
    public static String stringFromJAXBElement(JAXBElement<String> value) {
        try {
            if (value == null || value.getValue() == null) {
                logger.warn("JAXBElement veya içeriği null. Dönüşüm yapılmadı.");
                return null;
            }
            return value.getValue();
        } catch (Exception e) {
            logger.error("JAXBElement → String dönüşüm hatası.", e);
            return null;
        }
    }

    // String → XMLGregorianCalendar dönüşümü
    @Named("mapToXmlDate")
    public static XMLGregorianCalendar mapToXmlDate(String dateStr) {
        try {
            if (dateStr == null) {
                logger.warn("Verilen tarih stringi null. Dönüşüm yapılmadı.");
                return null;
            }
            GregorianCalendar cal = GregorianCalendar.from(
                    LocalDate.parse(dateStr).atStartOfDay(ZoneId.systemDefault())
            );
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(cal);
        } catch (Exception e) {
            logger.error("String → XMLGregorianCalendar dönüşüm hatası. Tarih: {}", dateStr, e);
            return null;
        }
    }
}
