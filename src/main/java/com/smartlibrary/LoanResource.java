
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
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoanResource {

    // Borrow a book
    @POST
    @Path("/borrow")
    public Response borrowBook(Map<String, Integer> data) {

        if (data == null || data.get("bookId") == null ||
                data.get("memberId") == null) {
            return Response.status(400)
                    .entity("bookId and memberId are required").build();
        }

        int bookId = data.get("bookId");
        int memberId = data.get("memberId");

        try (Connection con = Database.connect()) {

            con.setAutoCommit(false);

            try {
                // Check member
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM members WHERE id=?")) {

                    ps.setInt(1, memberId);

                    if (!ps.executeQuery().next()) {
                        con.rollback();
                        return Response.status(404)
                                .entity("Member not found").build();
                    }
                }

                // Check book availability
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT available FROM books WHERE id=? FOR UPDATE")) {

                    ps.setInt(1, bookId);
                    ResultSet rs = ps.executeQuery();

                    if (!rs.next()) {
                        con.rollback();
                        return Response.status(404)
                                .entity("Book not found").build();
                    }

                    if (!rs.getBoolean("available")) {
                        con.rollback();
                        return Response.status(409)
                                .entity("Book is already borrowed").build();
                    }
                }

                // Create loan
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO loans(book_id, member_id, loan_date) VALUES(?,?,?)")) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setDate(3, java.sql.Date.valueOf(java.time.LocalDate.now()));
                    ps.executeUpdate();
                }

                // Update book availability
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available=FALSE WHERE id=?")) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();

                return Response.status(201)
                        .entity(Map.of("message", "Book borrowed successfully"))
                        .build();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            return Response.serverError()
                    .entity("Borrowing failed: " + e.getMessage()).build();
        }
    }

    // Return a book
    @POST
    @Path("/return")
    public Response returnBook(Map<String, Integer> data) {

        if (data == null || data.get("bookId") == null) {
            return Response.status(400)
                    .entity("bookId is required").build();
        }

        int bookId = data.get("bookId");

        try (Connection con = Database.connect()) {

            con.setAutoCommit(false);

            try {
                int loanId;

                // Find active loan
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM loans WHERE book_id=? AND return_date IS NULL")) {

                    ps.setInt(1, bookId);
                    ResultSet rs = ps.executeQuery();

                    if (!rs.next()) {
                        con.rollback();
                        return Response.status(404)
                                .entity("No active loan found for this book").build();
                    }

                    loanId = rs.getInt("id");
                }

                // Record return date
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE loans SET return_date=? WHERE id=?")) {

                    ps.setDate(1, java.sql.Date.valueOf(java.time.LocalDate.now()));
                    ps.setInt(2, loanId);
                    ps.executeUpdate();
                }

                // Make book available again
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available=TRUE WHERE id=?")) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();

                return Response.ok(
                        Map.of("message", "Book returned successfully")).build();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            return Response.serverError()
                    .entity("Return failed: " + e.getMessage()).build();
        }
    }

    // View loan history
    @GET
    public Response getLoans() {

        List<Map<String, Object>> loans = new ArrayList<>();

        String sql = """
            SELECT l.id, b.title, m.name,
                   l.loan_date, l.return_date
            FROM loans l
            JOIN books b ON l.book_id = b.id
            JOIN members m ON l.member_id = m.id
            ORDER BY l.id DESC
        """;

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Map<String, Object> loan = new LinkedHashMap<>();

                loan.put("id", rs.getInt("id"));
                loan.put("book", rs.getString("title"));
                loan.put("member", rs.getString("name"));
                loan.put("loanDate", rs.getDate("loan_date").toString());

                java.sql.Date returnDate = rs.getDate("return_date");

                loan.put("returnDate",
                        returnDate == null ? null : returnDate.toString());

                loans.add(loan);
            }

            return Response.ok(loans).build();

        } catch (SQLException e) {
            return Response.serverError().entity(e.getMessage()).build();
        }
    }
}
