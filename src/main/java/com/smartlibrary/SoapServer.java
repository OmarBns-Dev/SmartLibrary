
package com.smartlibrary;

import jakarta.xml.ws.Endpoint;

public class SoapServer {

    public static void start() {
        String address = "http://localhost:8081/LibraryService";
        Endpoint.publish(address, new LibrarySoapService());
        System.out.println("SOAP service running at: " + address);
        System.out.println("WSDL: " + address + "?wsdl");
    }
}
