package ahmedmax.labb4.librarylabb2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a book in the library system.
 * Contains book details, authors, and genres.
 */
public class Book {
    private int bookId;
    private String isbn;
    private String title;
    private double rating;
    private String publisher;
    private List<Author> authors = new ArrayList<>();
    private List<Genre> genres = new ArrayList<>();

    /** Default constructor */
    public Book() {}

    /**
     * Constructs a book with ISBN and title.
     * @param isbn the book's ISBN
     * @param title the book's title
     */
    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }

    /** @return the book's unique ID */
    public int getBookId() { return bookId; }

    /** @param id sets the book's ID */
    public void setBookId(int id) { this.bookId = id; }

    /** @return the book's ISBN */
    public String getIsbn() { return isbn; }

    /** @param isbn sets the book's ISBN */
    public void setIsbn(String isbn) { this.isbn = isbn; }

    /** @return the book's title */
    public String getTitle() { return title; }

    /** @param title sets the book's title */
    public void setTitle(String title) { this.title = title; }

    /** @return the book's rating (0.0-5.0) */
    public double getRating() { return rating; }

    /** @param rating sets the book's rating */
    public void setRating(double rating) { this.rating = rating; }

    /** @return the book's publisher */
    public String getPublisher() { return publisher; }

    /** @param publisher sets the book's publisher */
    public void setPublisher(String publisher) { this.publisher = publisher; }

    /**
     * @return copy of the authors list
     */
    public List<Author> getAuthors() { return new ArrayList<>(authors); }

    /**
     * Adds an author to the book.
     * @param author the author to add
     */
    public void addAuthor(Author author) { authors.add(author); }

    /**
     * @return copy of the genres list
     */
    public List<Genre> getGenres() { return new ArrayList<>(genres); }

    /**
     * Adds a genre to the book.
     * @param genre the genre to add
     */
    public void addGenre(Genre genre) { genres.add(genre); }

    public String getAuthorAsString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < authors.size(); i++) {
            sb.append(authors.get(i).getName());
            if (i < authors.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public String getGenresAsString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < genres.size(); i++) {
            sb.append(genres.get(i).getName());
            if (i < genres.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s - %s (Betyg: %.1f)", title, isbn, rating);
    }
}
