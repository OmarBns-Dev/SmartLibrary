
package com.smartlibrary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(serviceName = "LibraryService")
public class LibrarySoapService {

    // Get a book by ID
    @WebMethod
    public Book getBookById(@WebParam(name = "id") int id) {

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM books WHERE id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                return new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("isbn"),
                        rs.getBoolean("available")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve book", e);
        }
    }

    // Count all books
    @WebMethod
    public String countBooks() {

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM books")) {

            rs.next();
            return "Total books: " + rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Could not count books", e);
        }
    }

    // Search books
    @WebMethod
    public String searchBooks(
            @WebParam(name = "keyword") String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return "Please enter a search keyword.";
        }

        StringBuilder result = new StringBuilder();

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT title, author FROM books " +
                     "WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ?")) {

            String search = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.append(rs.getString("title"))
                            .append(" by ")
                            .append(rs.getString("author"))
                            .append("\n");
                }
            }

            return result.length() == 0
                    ? "No books found."
                    : result.toString();

        } catch (SQLException e) {
            throw new RuntimeException("Could not search books", e);
        }
    }

    // Get member information
    @WebMethod
    public Member getMemberById(@WebParam(name = "id") int id) {

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM members WHERE id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                return new Member(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve member", e);
        }
    }

    // Get borrowing history for a member
    @WebMethod
    public String getLoanHistory(
            @WebParam(name = "memberId") int memberId) {

        StringBuilder result = new StringBuilder();

        String sql = """
            SELECT b.title, l.loan_date, l.return_date
            FROM loans l
            JOIN books b ON l.book_id = b.id
            WHERE l.member_id = ?
            ORDER BY l.id DESC
        """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.append("Book: ")
                            .append(rs.getString("title"))
                            .append(" | Borrowed: ")
                            .append(rs.getDate("loan_date"))
                            .append(" | Returned: ")
                            .append(rs.getDate("return_date") == null
                                    ? "Not returned"
                                    : rs.getDate("return_date"))
                            .append("\n");
                }
            }

            return result.length() == 0
                    ? "No loan history found."
                    : result.toString();

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve loan history", e);
        }
    }

    // Borrow a book
    @WebMethod
    public String borrowBook(
            @WebParam(name = "bookId") int bookId,
            @WebParam(name = "memberId") int memberId) {

        try (Connection con = Database.connect()) {

            con.setAutoCommit(false);

            try {
                // Check member
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM members WHERE id = ?")) {

                    ps.setInt(1, memberId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "Error: Member not found.";
                        }
                    }
                }

                // Check book and lock its row
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT available FROM books WHERE id = ? FOR UPDATE")) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "Error: Book not found.";
                        }

                        if (!rs.getBoolean("available")) {
                            con.rollback();
                            return "Error: Book is already borrowed.";
                        }
                    }
                }

                // Create loan
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO loans(book_id, member_id, loan_date) VALUES(?,?,?)")) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setDate(3, java.sql.Date.valueOf(
                            java.time.LocalDate.now()));

                    ps.executeUpdate();
                }

                // Update availability
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available = FALSE WHERE id = ?")) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();
                return "Book borrowed successfully.";

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Borrowing failed", e);
        }
    }

    // Return a book
    @WebMethod
    public String returnBook(
            @WebParam(name = "bookId") int bookId) {

        try (Connection con = Database.connect()) {

            con.setAutoCommit(false);

            try {
                int loanId;

                // Find active loan
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM loans " +
                        "WHERE book_id = ? AND return_date IS NULL")) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "Error: No active loan found.";
                        }

                        loanId = rs.getInt("id");
                    }
                }

                // Record return date
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE loans SET return_date = ? WHERE id = ?")) {

                    ps.setDate(1, java.sql.Date.valueOf(
                            java.time.LocalDate.now()));
                    ps.setInt(2, loanId);
                    ps.executeUpdate();
                }

                // Make book available
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available = TRUE WHERE id = ?")) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();
                return "Book returned successfully.";

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Returning book failed", e);
        }
    }
}
