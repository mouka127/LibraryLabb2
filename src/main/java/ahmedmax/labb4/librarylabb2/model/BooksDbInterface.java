package ahmedmax.labb4.librarylabb2.model;

import ahmedmax.labb4.librarylabb2.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb2.model.exceptions.InsertException;
import ahmedmax.labb4.librarylabb2.model.exceptions.SelectException;
import ahmedmax.labb4.librarylabb2.model.Author;
import ahmedmax.labb4.librarylabb2.model.Book;
import java.util.List;

public interface BooksDbInterface {
    boolean connect() throws ConnectionException;
    void disconnect() throws ConnectionException;

    List<Book> findByTitle(String title) throws SelectException;
    List<Book> findByAuthor(String name) throws SelectException;
    List<Book> findByIsbn(String isbn) throws SelectException;
    List<Book> findByGenre(String genre) throws SelectException;
    List<Book> findByRating(double minRating) throws SelectException;

    List<Author> getAllAuthors() throws SelectException;
    List<String> getAllGenres() throws SelectException;

    int getGenreId(String name) throws SelectException;

    List<Author> getAuthorsForBook(int bookId) throws SelectException;

    boolean addBook(Book book, List<Integer> authorIds, List<Integer> genreIds) throws InsertException;
    boolean rateBook(int bookId, int rating) throws InsertException;
    boolean addBookWithNewAuthors(Book book, List<String> authorNames, List<Integer> genreIds) throws InsertException;
}