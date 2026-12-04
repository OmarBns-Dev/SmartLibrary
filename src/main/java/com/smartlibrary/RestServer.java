
package com.smartlibrary;

import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

public class RestServer {

    public static void start() throws Exception {
        ResourceConfig config = new ResourceConfig();
        config.packages("com.smartlibrary");
        config.register(org.glassfish.jersey.jackson.JacksonFeature.class);

        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
            URI.create("http://localhost:8080/api/"), config);

        System.out.println("REST API running at http://localhost:8080/api/");
    }
}
