package ahmedmax.labb4.librarylabb2.model;

import ahmedmax.labb4.librarylabb2.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb2.model.exceptions.SelectException;
import com.mongodb.client.*;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.MongoClientSettings;
import com.mongodb.ConnectionString;
import org.bson.Document;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/**
 * MongoDB implementation av BooksDbInterface
 *
 * Collections struktur:
 * - books: bookId, title, isbn, publisher, rating, authorIds[], genreIds[]
 * - authors: authorId (inte _id!), name, age, nationality
 * - genres: genreId (inte _id!), name
 * - counters: _id (string), sequence_value
 */
public class MongoBooksDb implements BooksDbInterface {

    private MongoClient mongoClient;
    private MongoDatabase database;

    private MongoCollection<Document> booksCollection;
    private MongoCollection<Document> authorsCollection;
    private MongoCollection<Document> genresCollection;
    private MongoCollection<Document> countersCollection;

    private static final String DATABASE_NAME = "librarydb";
    private static final String CONNECTION_STRING = "mongodb://libraryAdmin:newStrongPassword123@localhost:27017/librarydb?authSource=admin";

    @Override
    public boolean connect() throws ConnectionException {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);

            booksCollection = database.getCollection("books");
            authorsCollection = database.getCollection("authors");
            genresCollection = database.getCollection("genres");
            countersCollection = database.getCollection("counters");

            database.listCollectionNames().first();

            System.out.println("✓ Connected to MongoDB: " + DATABASE_NAME);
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
                System.out.println("✓ Disconnected from MongoDB");
            }
        } catch (Exception e) {
            throw new ConnectionException("Failed to disconnect: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByTitle(String title) throws SelectException {
        try {
            Pattern pattern = Pattern.compile(title, Pattern.CASE_INSENSITIVE);
            List<Document> docs = booksCollection
                    .find(regex("title", pattern))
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
            List<Document> authorDocs = authorsCollection
                    .find(regex("name", pattern))
                    .into(new ArrayList<>());

            List<Book> result = new ArrayList<>();

            for (Document authorDoc : authorDocs) {
                int authorId = authorDoc.getInteger("authorId");  // OBS: authorId inte _id
                List<Document> bookDocs = booksCollection
                        .find(eq("authorIds", authorId))
                        .into(new ArrayList<>());

                result.addAll(convertDocumentsToBooks(bookDocs));
            }

            return result;

        } catch (Exception e) {
            throw new SelectException("Error finding by author: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByIsbn(String isbn) throws SelectException {
        try {
            List<Document> docs = booksCollection
                    .find(eq("isbn", isbn))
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
            List<Document> genreDocs = genresCollection
                    .find(regex("name", pattern))
                    .into(new ArrayList<>());

            List<Book> result = new ArrayList<>();

            for (Document genreDoc : genreDocs) {
                int genreId = genreDoc.getInteger("genreId");  // OBS: genreId inte _id
                List<Document> bookDocs = booksCollection
                        .find(eq("genreIds", genreId))
                        .into(new ArrayList<>());

                result.addAll(convertDocumentsToBooks(bookDocs));
            }

            return result;

        } catch (Exception e) {
            throw new SelectException("Error finding by genre: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByRating(double minRating) throws SelectException {
        try {
            List<Document> docs = booksCollection
                    .find(gte("rating", minRating))
                    .into(new ArrayList<>());

            return convertDocumentsToBooks(docs);

        } catch (Exception e) {
            throw new SelectException("Error finding by rating: " + e.getMessage());
        }
    }

    @Override
    public List<Author> getAllAuthors() throws SelectException {
        try {
            List<Document> docs = authorsCollection.find().into(new ArrayList<>());
            List<Author> authors = new ArrayList<>();

            for (Document doc : docs) {
                authors.add(new Author(
                        doc.getInteger("authorId"),  // OBS: authorId inte _id
                        doc.getString("name"),
                        doc.getInteger("age", 0),
                        doc.getString("nationality") != null ? doc.getString("nationality") : "Unknown"
                ));
            }

            return authors;

        } catch (Exception e) {
            throw new SelectException("Error getting all authors: " + e.getMessage());
        }
    }

    @Override
    public List<String> getAllGenres() throws SelectException {
        try {
            List<Document> docs = genresCollection.find().into(new ArrayList<>());
            List<String> genres = new ArrayList<>();

            for (Document doc : docs) {
                genres.add(doc.getString("name"));
            }

            return genres;

        } catch (Exception e) {
            throw new SelectException("Error getting all genres: " + e.getMessage());
        }
    }

    @Override
    public int getGenreId(String name) throws SelectException {
        try {
            Document doc = genresCollection.find(eq("name", name)).first();
            return doc != null ? doc.getInteger("genreId") : -1;  // OBS: genreId inte _id

        } catch (Exception e) {
            throw new SelectException("Error getting genre ID: " + e.getMessage());
        }
    }

    @Override
    public List<Author> getAuthorsForBook(int bookId) throws SelectException {
        try {
            Document bookDoc = booksCollection.find(eq("bookId", bookId)).first();

            if (bookDoc == null) {
                return new ArrayList<>();
            }

            List<Integer> authorIds = bookDoc.getList("authorIds", Integer.class);
            if (authorIds == null || authorIds.isEmpty()) {
                return new ArrayList<>();
            }

            List<Author> authors = new ArrayList<>();

            for (Integer authorId : authorIds) {
                Document authorDoc = authorsCollection.find(eq("authorId", authorId)).first();  // OBS: authorId

                if (authorDoc != null) {
                    authors.add(new Author(
                            authorDoc.getInteger("authorId"),
                            authorDoc.getString("name"),
                            authorDoc.getInteger("age", 0),
                            authorDoc.getString("nationality") != null ?
                                    authorDoc.getString("nationality") : "Unknown"
                    ));
                }
            }

            return authors;

        } catch (Exception e) {
            throw new SelectException("Error getting authors for book: " + e.getMessage());
        }
    }

    @Override
    public boolean addBook(Book book, List<Integer> authorIds, List<Integer> genreIds) throws SelectException {
        try {

            int bookId = getNextSequence("book_id");
            book.setBookId(bookId);
            List<Integer> finalGenreIds = genreIds;

            if ((genreIds == null || genreIds.isEmpty()) && !book.getGenres().isEmpty()) {
                finalGenreIds = new ArrayList<>();
                for (String genreName : book.getGenres()) {
                    int genreId = getGenreId(genreName);
                    if (genreId != -1) {
                        finalGenreIds.add(genreId);
                    }
                }
            }

            if (finalGenreIds == null || finalGenreIds.isEmpty()) {
                throw new SelectException("Book must have at least one genre");
            }

            Document bookDoc = new Document()
                    .append("bookId", bookId)
                    .append("title", book.getTitle())
                    .append("isbn", book.getIsbn())
                    .append("publisher", book.getPublisher())
                    .append("rating", book.getRating())
                    .append("authorIds", authorIds)
                    .append("genreIds", finalGenreIds);

            booksCollection.insertOne(bookDoc);

            return true;

        } catch (Exception e) {
            throw new SelectException("Error adding book: " + e.getMessage());
        }
    }

    @Override
    public boolean rateBook(int bookId, int rating) throws SelectException {
        try {
            if (rating < 1 || rating > 5) {
                throw new SelectException("Rating must be between 1 and 5");
            }

            booksCollection.updateOne(
                    eq("bookId", bookId),
                    set("rating", (double) rating)
            );

            return true;

        } catch (Exception e) {
            throw new SelectException("Error rating book: " + e.getMessage());
        }
    }

    @Override
    public boolean addBookWithNewAuthors(Book book, List<String> authorNames, List<Integer> genreIds) throws SelectException {
        try {
            List<Integer> authorIds = new ArrayList<>();

            for (String authorName : authorNames) {
                Document existingAuthor = authorsCollection.find(eq("name", authorName)).first();

                if (existingAuthor != null) {
                    authorIds.add(existingAuthor.getInteger("authorId"));
                } else {
                    int authorId = getNextSequence("author_id");
                    Document newAuthor = new Document()
                            .append("authorId", authorId)  // OBS: authorId inte _id
                            .append("name", authorName)
                            .append("age", 0)
                            .append("nationality", "Unknown");

                    authorsCollection.insertOne(newAuthor);
                    authorIds.add(authorId);
                }
            }

            return addBook(book, authorIds, genreIds);

        } catch (Exception e) {
            throw new SelectException("Error adding book with new authors: " + e.getMessage());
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
            // Om counter inte finns, skapa den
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

                List<Integer> authorIds = doc.getList("authorIds", Integer.class);
                if (authorIds != null) {
                    for (Integer authorId : authorIds) {
                        Document authorDoc = authorsCollection.find(eq("authorId", authorId)).first();  // OBS: authorId
                        if (authorDoc != null) {
                            Author author = new Author(
                                    authorDoc.getInteger("authorId"),
                                    authorDoc.getString("name"),
                                    authorDoc.getInteger("age", 0),
                                    authorDoc.getString("nationality") != null ?
                                            authorDoc.getString("nationality") : "Unknown"
                            );
                            book.addAuthor(author);
                        }
                    }
                }

                List<Integer> genreIds = doc.getList("genreIds", Integer.class);
                if (genreIds != null) {
                    for (Integer genreId : genreIds) {
                        Document genreDoc = genresCollection.find(eq("genreId", genreId)).first();  // OBS: genreId
                        if (genreDoc != null) {
                            book.addGenre(genreDoc.getString("name"));
                        }
                    }
                }

                books.add(book);

            } catch (Exception e) {
                System.err.println("Error converting document: " + e.getMessage());
            }
        }

        return books;
    }
}