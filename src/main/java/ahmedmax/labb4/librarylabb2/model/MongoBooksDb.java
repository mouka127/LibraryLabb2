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
    private static final String CONNECTION_STRING = "mongodb://libraryAdmin:newStrongPassword123@localhost:27017/librarydb?authSource=admin";

    @Override
    public boolean connect() throws ConnectionException {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            booksCollection = database.getCollection("books");
            countersCollection = database.getCollection("counters");
            return true;
        } catch (Exception e) {
            throw new ConnectionException("Failed to connect: " + e.getMessage());
        }
    }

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

    @Override
    public int getGenreId(String name) throws SelectException {
        try {
            if (name == null || name.trim().isEmpty()) {
                return 0;
            }

            String normalizedName = name.trim();

            // Sök efter genren i alla böcker
            List<Document> books = booksCollection.find().into(new ArrayList<>());

            for (Document book : books) {
                List<Document> genreDocs = book.getList("genres", Document.class);
                if (genreDocs != null) {
                    for (Document genreDoc : genreDocs) {
                        if (genreDoc.getString("name").equalsIgnoreCase(normalizedName)) {
                            return genreDoc.getInteger("genreId");
                        }
                    }
                }
            }
            throw new SelectException("Genre '" + name + "' finns inte i systemet");

        } catch (Exception e) {
            throw new SelectException("Error getting genre ID: " + e.getMessage());
        }
    }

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


    @Override
    public boolean rateBook(int bookId, double rating) throws SelectException { // Ändra till double
        try {
            if (rating < 1.0 || rating > 5.0) { // Ändra till double
                throw new SQLException("Rating must be between 1.0 and 5.0");
            }

            UpdateResult result = booksCollection.updateOne(
                    eq("bookId", bookId),
                    set("rating", rating) // Sparar direkt som double
            );

            System.out.println("DEBUG: Rating book " + bookId + " with rating " + rating +
                    ", modified count: " + result.getModifiedCount());

            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            throw new SelectException("Error rating book: " + e.getMessage());
        }
    }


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
                e.printStackTrace();
            }
        }
        return books;
    }
}