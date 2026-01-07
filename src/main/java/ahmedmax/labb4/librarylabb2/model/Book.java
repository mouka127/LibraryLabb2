package ahmedmax.labb4.librarylabb2.model;

import java.util.ArrayList;
import java.util.List;

public class Book {
    private int bookId;
    private String isbn;
    private String title;
    private double rating;
    private String publisher;
    private List<Author> authors = new ArrayList<>();
    private List<Genre> genres = new ArrayList<>();

    public Book() {}

    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int id) { this.bookId = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public List<Author> getAuthors() { return new ArrayList<>(authors); }
    public void addAuthor(Author author) { authors.add(author); }

    public List<Genre> getGenres() { return new ArrayList<>(genres); }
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
