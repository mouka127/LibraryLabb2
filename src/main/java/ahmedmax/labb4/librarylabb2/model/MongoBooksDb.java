package ahmedmax.labb4.librarylabb2.model;

import ahmedmax.labb4.librarylabb2.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb2.model.exceptions.SelectException;
import com.mongodb.client.*;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.MongoClientSettings;
import com.mongodb.ConnectionString;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;

import javax.print.Doc;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.descending;
import static com.mongodb.client.model.Updates.*;

public class MongoBooksDb implements BooksDbInterface {

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> booksCollection;
    private MongoCollection<Document> countersCollection;

    private static final String DATABASE_NAME = "librarydb";
    private static final String CONNECTION_STRING = "mongodb://clientApp:clientPassword@localhost:27017/librarydb?authSource=admin";


    /**
     * Establishes connection to the database.
     * @return true if connection successful
     * @throws ConnectionException if connection fails
     */
    @Override
    public boolean connect() throws ConnectionException {
        try {
            ConnectionString connString = new ConnectionString(CONNECTION_STRING);

            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(connString)
                    .build();

            mongoClient = MongoClients.create(settings);
            database = mongoClient.getDatabase(DATABASE_NAME);
            booksCollection = database.getCollection("books");
            countersCollection = database.getCollection("counters");
            return true;
        } catch (Exception e) {
            throw new ConnectionException("Failed to connect: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection.
     * @throws ConnectionException if disconnection fails
     */
    @Override
    public void disconnect() throws ConnectionException {
        try {
            if (mongoClient != null) {
                mongoClient.close();
            }
        } catch (Exception e) {
            throw new ConnectionException("Failed to disconnect: " + e.getMessage());
        }
    }

    /**
     * Searches for books by title using pattern matching.
     * @param title the title to search for
     * @return list of matching books
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByTitle(String title) throws SelectException {
        try {
            String searchTitle = Pattern.quote(title.trim());
            Pattern pattern = Pattern.compile("^" + searchTitle, Pattern.CASE_INSENSITIVE);
            List<Document> docs = booksCollection
                    .find(regex("title", pattern))
                    .sort(descending("rating"))
                    .into(new ArrayList<>());
            return convertDocumentsToBooks(docs);
        } catch (Exception e) {
            throw new SelectException("Error finding by title: " + e.getMessage());
        }
    }

    /**
     * Searches for books by author name
     * @param name the author's name to search for
     * @return list of books by the author
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByAuthor(String name) throws SelectException {
        try {
            Pattern pattern = Pattern.compile(name, Pattern.CASE_INSENSITIVE);
            List<Document> docs = booksCollection
                    .find(regex("authors.name", pattern))
                    .sort(descending("rating"))
                    .into(new ArrayList<>());
            return convertDocumentsToBooks(docs);
        } catch (Exception e) {
            throw new SelectException("Error finding by author: " + e.getMessage());
        }
    }

    /**
     * Searches for a book by ISBN
     * @param isbn the ISBN to search for
     * @return list containing the book
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByIsbn(String isbn) throws SelectException {
        try {
            List<Document> docs = booksCollection
                    .find(eq("isbn", isbn))
                    .sort(descending("rating"))
                    .into(new ArrayList<>());
            return convertDocumentsToBooks(docs);
        } catch (Exception e) {
            throw new SelectException("Error finding by ISBN: " + e.getMessage());
        }
    }

    /**
     * Searches for books by genre.
     * @param genre the genre name to search for
     * @return list of books in the genre
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByGenre(String genre) throws SelectException {
        try {
            Pattern pattern = Pattern.compile(genre, Pattern.CASE_INSENSITIVE);
            List<Document> docs = booksCollection
                    .find(regex("genres.name", pattern))
                    .sort(descending("rating"))
                    .into(new ArrayList<>());
            return convertDocumentsToBooks(docs);
        } catch (Exception e) {
            throw new SelectException("Error finding by genre: " + e.getMessage());
        }
    }

    /**
     * Searches for books with minimum rating.
     * @param minRating the minimum rating
     * @return list of books with rating >= minRating
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByRating(double minRating) throws SelectException {
        try {
            List<Document> docs = booksCollection
                    .find(gte("rating", minRating))
                    .sort(descending("rating"))
                    .into(new ArrayList<>());
            return convertDocumentsToBooks(docs);
        } catch (Exception e) {
            throw new SelectException("Error finding by rating: " + e.getMessage());
        }
    }

    /**
     * Gets all authors from the database.
     * @return list of all authors
     * @throws SQLException if query fails
     */
    @Override
    public List<Author> getAllAuthors() throws SelectException {
        try {
            List<Author> authors = new ArrayList<>();
            List<Document> books = booksCollection.find().into(new ArrayList<>());

            for (Document book : books) {
                List<Document> authorDocs = book.getList("authors", Document.class);
                if (authorDocs != null) {
                    for (Document authorDoc : authorDocs) {
                        int authorId = authorDoc.getInteger("authorId");
                        boolean exists = false;
                        for (Author existing : authors) {
                            if (existing.getAuthorID() == authorId) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            authors.add(new Author(
                                    authorId,
                                    authorDoc.getString("name"),
                                    authorDoc.getInteger("age"),
                                    authorDoc.getString("nationality")
                            ));
                        }
                    }
                }
            }
            return authors;
        } catch (Exception e) {
            throw new SelectException("Error getting all authors: " + e.getMessage());
        }
    }

    /**
     * Gets all genre names from the database.
     * @return list of all genre names
     * @throws SQLException if query fails
     */
    @Override
    public List<Genre> getAllGenres() throws SelectException {
        try {
            List<Genre> genres = new ArrayList<>();
            List<Document> books = booksCollection.find().into(new ArrayList<>());

            for (Document book : books) {
                List<Document> genreDocs = book.getList("genres", Document.class);
                if (genreDocs != null) {
                    for (Document genreDoc : genreDocs){
                        int genreId = genreDoc.getInteger("genreId");
                        String name = genreDoc.getString("name");

                        boolean exists = false;
                        for (Genre existing : genres){
                            if (existing.getGenreId() == genreId) {
                                exists = true;
                                break;
                            }
                            if (existing.getName().equalsIgnoreCase(name)) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists){
                            Genre genre = new Genre();
                            genre.setGenreId(genreId);
                            genre.setName(name);
                            genres.add(genre);
                        }
                    }
                }
            }
            return genres;
        } catch (Exception e) {
            throw new SelectException("Error getting all genres: " + e.getMessage());
        }
    }

    /**
     * Gets all authors for a specific book.
     * @param bookId the book's ID
     * @return list of authors for the book
     * @throws SelectException if query fails
     */
    @Override
    public List<Author> getAuthorsForBook(int bookId) throws SelectException {
        try {
            Document bookDoc = booksCollection.find(eq("bookId", bookId)).first();
            List<Author> authors = new ArrayList<>();

            if (bookDoc != null) {
                List<Document> authorDocs = bookDoc.getList("authors", Document.class);
                if (authorDocs != null) {
                    for (Document authorDoc : authorDocs) {
                        authors.add(new Author(
                                authorDoc.getInteger("authorId"),
                                authorDoc.getString("name"),
                                authorDoc.getInteger("age"),
                                authorDoc.getString("nationality")
                        ));
                    }
                }
            }
            return authors;
        } catch (Exception e) {
            throw new SelectException("Error getting authors for book: " + e.getMessage());
        }
    }

    /**
     * Adds a new book to the database.
     * @param book the book to add
     * @param authorIds list of author IDs for the book
     * @param selectedGenres list of genre IDs for the book
     * @return true if successful
     * @throws SQLException if insert fails
     */
    @Override
    public boolean addBook(Book book, List<Integer> authorIds, List<Genre> selectedGenres) throws SelectException {
        try {
            int bookId = getNextSequence("book_id");
            book.setBookId(bookId);

            List<Author> allAuthors = getAllAuthors();
            List<Document> authors = new ArrayList<>();

            for (Integer authorId : authorIds) {
                boolean authorFound = false;
                for (Author author : allAuthors) {
                    if (author.getAuthorID() == authorId) {
                        authors.add(new Document()
                                .append("authorId", authorId)
                                .append("name", author.getName())
                                .append("age", author.getAge())
                                .append("nationality", author.getNationality()));
                        authorFound = true;
                        break;
                    }
                }

                if (!authorFound) {
                    throw new SelectException("Författare med ID " + authorId + " finns inte i systemet");
                }
            }

            List<Genre> allGenres = getAllGenres();
            List<Document> genreDocs = new ArrayList<>();

            for (Genre selectedGenre : selectedGenres) {
                boolean genreFound = false;
                for (Genre existingGenre : allGenres) {
                    if (existingGenre.getName().equalsIgnoreCase(selectedGenre.getName())) {
                        genreDocs.add(new Document()
                                .append("genreId", existingGenre.getGenreId())
                                .append("name", existingGenre.getName()));
                        selectedGenre.setGenreId(existingGenre.getGenreId());
                        genreFound = true;
                        break;
                    }
                }

                if (!genreFound) {
                    throw new SelectException("Genren '" + selectedGenre.getName() + "' finns inte i systemet");
                }
            }

            Document bookDoc = new Document()
                    .append("bookId", bookId)
                    .append("title", book.getTitle())
                    .append("isbn", book.getIsbn())
                    .append("publisher", book.getPublisher())
                    .append("rating", book.getRating())
                    .append("authors", authors)
                    .append("genres", genreDocs);

            booksCollection.insertOne(bookDoc);
            System.out.println("DEBUG: Book added with existing genres: " + selectedGenres);
            return true;
        } catch (Exception e) {
            throw new SelectException("Error adding book: " + e.getMessage());
        }
    }

    /**
     * Rates a book by updating its rating.
     * @param bookId the book's ID
     * @param rating the new rating (1-5)
     * @return true if update successful
     * @throws SQLException if update fails
     */
    @Override
    public boolean rateBook(int bookId, double rating) throws SelectException {
        try {
            if (rating < 1.0 || rating > 5.0) {
                throw new SQLException("Rating must be between 1.0 and 5.0");
            }

            UpdateResult result = booksCollection.updateOne(
                    eq("bookId", bookId),
                    set("rating", rating)
            );

            System.out.println("DEBUG: Rating book " + bookId + " with rating " + rating +
                    ", modified count: " + result.getModifiedCount());

            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            throw new SelectException("Error rating book: " + e.getMessage());
        }
    }

    /**
     * Gets the next sequence from the counters collection and increments the counter with one
     * @param counterName counter name from collection
     * @return the value after update
     */
    private int getNextSequence(String counterName) {
        FindOneAndUpdateOptions options = new FindOneAndUpdateOptions()
                .returnDocument(ReturnDocument.AFTER);

        Document counter = countersCollection.findOneAndUpdate(
                eq("_id", counterName),
                inc("sequence_value", 1),
                options
        );

        if (counter == null) {
            Document newCounter = new Document()
                    .append("_id", counterName)
                    .append("sequence_value", 1);
            countersCollection.insertOne(newCounter);
            return 1;
        }

        return counter.getInteger("sequence_value");
    }

    /**
     * Converts a document (row) in a collection to a book with values
     * @param docs the documents in collection
     * @return list of books
     */
    private List<Book> convertDocumentsToBooks(List<Document> docs) {
        List<Book> books = new ArrayList<>();

        for (Document doc : docs) {
            try {
                Book book = new Book();
                book.setBookId(doc.getInteger("bookId"));
                book.setTitle(doc.getString("title"));
                book.setIsbn(doc.getString("isbn"));
                book.setPublisher(doc.getString("publisher"));

                Object ratingObj = doc.get("rating");
                if (ratingObj instanceof Double) {
                    book.setRating((Double) ratingObj);
                } else if (ratingObj instanceof Integer) {
                    book.setRating(((Integer) ratingObj).doubleValue());
                } else {
                    book.setRating(0.0);
                }

                List<Document> authorDocs = doc.getList("authors", Document.class);
                if (authorDocs != null) {
                    for (Document authorDoc : authorDocs) {
                        Author author = new Author(
                                authorDoc.getInteger("authorId"),
                                authorDoc.getString("name"),
                                authorDoc.getInteger("age"),
                                authorDoc.getString("nationality")
                        );
                        book.addAuthor(author);
                    }
                }

                List<Document> genreDocs = doc.getList("genres", Document.class);
                if (genreDocs != null) {
                    for (Document genreDoc : genreDocs) {
                       Genre genre = new Genre();
                       genre.setGenreId(genreDoc.getInteger("genreId"));
                       genre.setName(genreDoc.getString("name"));
                       book.addGenre(genre);
                    }
                }

                books.add(book);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
        return books;
    }
}