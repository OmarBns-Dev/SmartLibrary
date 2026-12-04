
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

@Path("/members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberResource {


    @GET
    public Response getMembers() {

        List<Map<String, Object>> members = new ArrayList<>();

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, name, email FROM members ORDER BY id")) {

            while (rs.next()) {
                Map<String, Object> member = new LinkedHashMap<>();
                member.put("id", rs.getInt("id"));
                member.put("name", rs.getString("name"));
                member.put("email", rs.getString("email"));
                members.add(member);
            }

            return Response.ok(members).build();

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }


    @GET
    @Path("/{id}")
    public Response getMember(@PathParam("id") int id) {

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, name, email FROM members WHERE id=?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Response.status(404).entity("Member not found").build();
                }

                Map<String, Object> member = new LinkedHashMap<>();
                member.put("id", rs.getInt("id"));
                member.put("name", rs.getString("name"));
                member.put("email", rs.getString("email"));

                return Response.ok(member).build();
            }

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

    @POST
    public Response addMember(Map<String, String> data) {

        if (data == null || data.get("name") == null ||
                data.get("name").isBlank()) {
            return Response.status(400).entity("Member name is required").build();
        }

        String name = data.get("name").trim();
        String email = data.get("email");

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO members(name, email) VALUES(?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email == null || email.isBlank() ? null : email.trim());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return Response.status(201)
                            .entity(Map.of(
                                    "id", keys.getInt(1),
                                    "name", name,
                                    "email", email == null ? "" : email
                            )).build();
                }
            }

            return Response.status(201).entity("Member added").build();

        } catch (SQLException e) {
            if (e.getErrorCode() == 23505) {
                return Response.status(409).entity("Email already exists").build();
            }
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

   
    @PUT
    @Path("/{id}")
    public Response updateMember(@PathParam("id") int id,
                                 Map<String, String> data) {

        if (data == null || data.get("name") == null ||
                data.get("name").isBlank()) {
            return Response.status(400).entity("Member name is required").build();
        }

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE members SET name=?, email=? WHERE id=?")) {

            ps.setString(1, data.get("name").trim());

            String email = data.get("email");
            ps.setString(2, email == null || email.isBlank() ? null : email.trim());

            ps.setInt(3, id);

            if (ps.executeUpdate() == 0) {
                return Response.status(404).entity("Member not found").build();
            }

            return Response.ok("Member updated successfully").build();

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }

   
    @DELETE
    @Path("/{id}")
    public Response deleteMember(@PathParam("id") int id) {

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM members WHERE id=?")) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                return Response.status(404).entity("Member not found").build();
            }

            return Response.noContent().build();

        } catch (SQLException e) {
            return Response.status(409)
                    .entity("Cannot delete this member because they have loan records")
                    .build();
        }
    }
}
