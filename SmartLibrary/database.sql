-- SmartLibrary : Création de la base de données

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(30) UNIQUE,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE
);

CREATE TABLE loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL,
    return_date DATE,
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (member_id) REFERENCES members(id)
);

-- Données de test

INSERT INTO books (title, author, isbn) VALUES
('The Hobbit', 'J.R.R. Tolkien', '9780547928227'),
('1984', 'George Orwell', '9780451524935'),
('Dune', 'Frank Herbert', '9780441172719'),
('The Alchemist', 'Paulo Coelho', '9780061122415');

INSERT INTO members (name, email) VALUES
('John Smith', 'john@example.com'),
('Sarah Johnson', 'sarah@example.com');