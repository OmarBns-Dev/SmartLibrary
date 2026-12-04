
package com.smartlibrary;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:h2:file:./data/smartlibrary";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initialize() {

        try (Connection con = connect();
             Statement stmt = con.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(150) NOT NULL,
                    author VARCHAR(100) NOT NULL,
                    isbn VARCHAR(30) UNIQUE,
                    available BOOLEAN DEFAULT TRUE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS members (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    email VARCHAR(150) UNIQUE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS loans (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    book_id INT NOT NULL,
                    member_id INT NOT NULL,
                    loan_date DATE NOT NULL,
                    return_date DATE,
                    FOREIGN KEY (book_id) REFERENCES books(id),
                    FOREIGN KEY (member_id) REFERENCES members(id)
                )
            """);

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM books")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("""
                        INSERT INTO books(title, author, isbn) VALUES
                        ('The Hobbit', 'J.R.R. Tolkien', '9780547928227'),
                        ('1984', 'George Orwell', '9780451524935'),
                        ('Dune', 'Frank Herbert', '9780441172719'),
                        ('The Alchemist', 'Paulo Coelho', '9780061122415')
                    """);
                }
            }

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM members")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("""
                        INSERT INTO members(name, email) VALUES
                        ('John Smith', 'john@example.com'),
                        ('Sarah Johnson', 'sarah@example.com')
                    """);
                }
            }

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
