
package com.smartlibrary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    private Map<String, Object> book(ResultSet rs) throws SQLException {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("id", rs.getInt("id"));
        b.put("title", rs.getString("title"));
        b.put("author", rs.getString("author"));
        b.put("isbn", rs.getString("isbn"));
        b.put("available", rs.getBoolean("available"));
        return b;
    }

    @GET
    public Response getBooks() {
        List<Map<String, Object>> books = new ArrayList<>();

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM books ORDER BY id")) {

            while (rs.next()) books.add(book(rs));
            return Response.ok(books).build();

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getBook(@PathParam("id") int id) {
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM books WHERE id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return Response.status(404).entity("Book not found").build();
            return Response.ok(book(rs)).build();

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

    @POST
    public Response addBook(Map<String, Object> data) {
        String title = data == null ? null : (String) data.get("title");
        String author = data == null ? null : (String) data.get("author");
        String isbn = data == null ? null : (String) data.get("isbn");

        if (title == null || title.isBlank() || author == null || author.isBlank())
            return Response.status(400).entity("Title and author are required").build();

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO books(title,author,isbn) VALUES(?,?,?)",
                 Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return Response.status(201).entity(Map.of("id", keys.getInt(1), "message", "Book added")).build();

        } catch (SQLException e) {
            return Response.status(409).entity("Could not add book: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateBook(@PathParam("id") int id, Map<String, Object> data) {
        if (data == null || data.get("title") == null || data.get("author") == null)
            return Response.status(400).entity("Title and author are required").build();

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE books SET title=?, author=?, isbn=?, available=? WHERE id=?")) {

            ps.setString(1, data.get("title").toString());
            ps.setString(2, data.get("author").toString());
            ps.setString(3, data.get("isbn") == null ? null : data.get("isbn").toString());
            ps.setBoolean(4, data.get("available") == null || Boolean.parseBoolean(data.get("available").toString()));
            ps.setInt(5, id);

            if (ps.executeUpdate() == 0) return Response.status(404).entity("Book not found").build();
            return Response.ok(Map.of("message", "Book updated")).build();

        } catch (SQLException e) {
            return Response.status(409).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteBook(@PathParam("id") int id) {
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE id=?")) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) return Response.status(404).entity("Book not found").build();
            return Response.noContent().build();

        } catch (SQLException e) {
            return Response.status(409).entity("Cannot delete this book: it may have loan records").build();
        }
    }
}
