
package com.smartlibrary;

import java.nio.file.Files;
import java.nio.file.Paths;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@jakarta.ws.rs.Path("/")
public class WebResource {

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response home() throws Exception {
        var file = Paths.get("src/main/webapp/index.html");
        return Response.ok(Files.readString(file)).build();
    }
}
