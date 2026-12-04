
package com.smartlibrary;

public class Main {
    public static void main(String[] args) throws Exception {
        Database.initialize();
        RestServer.start();
        SoapServer.start();

        System.out.println("SmartLibrary is running!");
        Thread.currentThread().join();
    }
}
