package tn.iset.camping.exception;

import jakarta.xml.ws.WebFault;


@WebFault(name = "HebergementFault")
public class HebergementException extends Exception {

    public HebergementException(String message) {
        super(message);
    }
}