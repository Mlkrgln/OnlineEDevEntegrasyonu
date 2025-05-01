package org.entegrasyon.service;

import org.entegrasyon.wsdl.KisiselSorgulamaGType;
import org.entegrasyon.wsdl.BeyanBilgileriSorgulamaCType;
import org.entegrasyon.wsdl.BorcSorgulamaCType;
import org.entegrasyon.wsdl.SicilSorgulamaCType;

public interface EdevletService {

    SicilSorgulamaCType sicilSorgula(KisiselSorgulamaGType soapInput);
    BorcSorgulamaCType borcSorgula(KisiselSorgulamaGType soapInput);
    BeyanBilgileriSorgulamaCType beyanSorgula(KisiselSorgulamaGType soapInput);
}
