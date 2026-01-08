package ahmedmax.labb4.librarylabb2.model;

import ahmedmax.labb4.librarylabb2.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb2.model.exceptions.InsertException;
import ahmedmax.labb4.librarylabb2.model.exceptions.SelectException;
import ahmedmax.labb4.librarylabb2.model.Author;
import ahmedmax.labb4.librarylabb2.model.Book;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface for database operations in the library system.
 * Defines contract for connecting to database and performing CRUD operations.
 */

public interface BooksDbInterface {
    /**
     * Establishes connection to the database.
     * @return true if connection successful
     * @throws ConnectionException if connection fails
     */
    boolean connect() throws ConnectionException;

    /**
     * Closes the database connection.
     * @throws ConnectionException if disconnection fails
     */
    void disconnect() throws ConnectionException;

    /**
     * Searches for books by title using pattern matching.
     * @param title the title to search for
     * @return list of matching books
     * @throws SelectException if query fails
     */
    List<Book> findByTitle(String title) throws SelectException;

    /**
     * Searches for books by author name
     * @param name the author's name to search for
     * @return list of books by the author
     * @throws SelectException if query fails
     */
    List<Book> findByAuthor(String name) throws SelectException;

    /**
     * Searches for a book by ISBN
     * @param isbn the ISBN to search for
     * @return list containing the book
     * @throws SelectException if query fails
     */
    List<Book> findByIsbn(String isbn) throws SelectException;

    /**
     * Searches for books by genre.
     * @param genre the genre name to search for
     * @return list of books in the genre
     * @throws SelectException if query fails
     */
    List<Book> findByGenre(String genre) throws SelectException;

    /**
     * Searches for books with minimum rating.
     * @param minRating the minimum rating
     * @return list of books with rating >= minRating
     * @throws SelectException if query fails
     */
    List<Book> findByRating(double minRating) throws SelectException;

    /**
     * Gets all authors from the database.
     * @return list of all authors
     * @throws SQLException if query fails
     */
    List<Author> getAllAuthors() throws SelectException;

    /**
     * Gets all genre names from the database.
     * @return list of all genre names
     * @throws SQLException if query fails
     */
    List<Genre> getAllGenres() throws SelectException;

    /**
     * Gets all authors for a specific book.
     * @param bookId the book's ID
     * @return list of authors for the book
     * @throws SelectException if query fails
     */
    List<Author> getAuthorsForBook(int bookId) throws SelectException;


    /**
     * Adds a new book to the database.
     * @param book the book to add
     * @param authorIds list of author IDs for the book
     * @param genreNames list of genre IDs for the book
     * @return true if successful
     * @throws SQLException if insert fails
     */
    boolean addBook(Book book, List<Integer> authorIds, List<Genre> genreNames) throws InsertException;

    /**
     * Rates a book by updating its rating.
     * @param bookId the book's ID
     * @param rating the new rating (1-5)
     * @return true if update successful
     * @throws SQLException if update fails
     */
    boolean rateBook(int bookId, double rating) throws InsertException; // Ändra till double
}