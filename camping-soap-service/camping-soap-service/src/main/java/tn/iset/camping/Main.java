package tn.iset.camping;

import jakarta.xml.ws.Endpoint;
import tn.iset.camping.service.HebergementService;

public class Main {

    public static void main(String[] args) {
        String adresse = "http://localhost:8086/camping/hebergements";
        Endpoint.publish(adresse, new HebergementService());
        System.out.println("Service SOAP démarré : " + adresse);
        System.out.println("WSDL : " + adresse + "?wsdl");
    }
}