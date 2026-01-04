package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.Author;
import ahmedmax.labb4.librarylabb2.model.Book;
import ahmedmax.labb4.librarylabb2.model.BooksDbInterface;
import ahmedmax.labb4.librarylabb2.model.SearchMode;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static javafx.scene.control.Alert.AlertType.*;

public class LibController {

    private final BooksPane booksView; // view
    private final BooksDbInterface booksDb; // model

    public LibController(BooksDbInterface booksDb, BooksPane booksView) {
        this.booksDb = booksDb;
        this.booksView = booksView;
    }

    public void initializeEventHandlers(){
        booksView.addEventHandlers();
    }

    public void connectToDatabase() {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    boolean success = booksDb.connect();
                    if (success) {
                        System.out.println("Ansluten");
                    }
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte ansluta: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void disconnectFromDatabase() {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    booksDb.disconnect();
                    System.out.println("Frånkopplad");
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte frånkoppla: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    protected void onSearchSelected(String searchFor, SearchMode mode) {
        if (searchFor == null || searchFor.trim().isEmpty()) {
            booksView.showAlertAndWait("Ange en sökterm", WARNING);
            return;
        }

        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<Book> result = new ArrayList<>();
                    switch (mode) {
                        case Title:
                            result = booksDb.findByTitle(searchFor.trim());
                            break;
                        case ISBN:
                            result = booksDb.findByIsbn(searchFor.trim());
                            break;
                        case Author:
                            result = booksDb.findByAuthor(searchFor.trim());
                            break;
                        case Genre:
                            result = booksDb.findByGenre(searchFor.trim());
                            break;
                        case Rating:
                            try {
                                double minRating = Double.parseDouble(searchFor.trim());
                                result = booksDb.findByRating(minRating);
                            } catch (NumberFormatException e) {
                                throw new RuntimeException("Ange giltig nummer för rating");
                            }
                            break;
                        default:
                            result = new ArrayList<>();
                    }

                    final List<Book> finalResult = result;
                    Platform.runLater(new Runnable() {
                        public void run() {
                            if (finalResult == null || finalResult.isEmpty()) {
                                booksView.showAlertAndWait("Inga resultat hittades.", INFORMATION);
                            } else {
                                booksView.displayBooks(finalResult);
                            }
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Databasfel: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void getAllAuthors(Consumer<List<Author>> onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<Author> authors = booksDb.getAllAuthors();
                    if (onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.accept(authors);
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void getAllGenres(Consumer<List<String>> onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<String> genres = booksDb.getAllGenres();
                    if (onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.accept(genres);
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void getGenreId(String name, Consumer<Integer> onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    Integer genreId = booksDb.getGenreId(name);
                    if (onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.accept(genreId);
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void getAuthorsForBook(int bookId, Consumer<List<Author>> onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<Author> authors = booksDb.getAuthorsForBook(bookId);
                    if (onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.accept(authors);
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void addBook(Book book, List<Integer> authorIds, List<Integer> genreIds, Runnable onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    boolean success = booksDb.addBook(book, authorIds, genreIds);
                    if (success && onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.run();
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void rateBook(int bookId, int rating, Runnable onSuccess, Consumer<Throwable> onError) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    boolean success = booksDb.rateBook(bookId, rating);
                    if (success && onSuccess != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onSuccess.run();
                            }
                        });
                    }
                } catch (Exception e) {
                    if (onError != null) {
                        Platform.runLater(new Runnable() {
                            public void run() {
                                onError.accept(e);
                            }
                        });
                    }
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void showBookDetailsWithAuthors(Book book) {
        getAuthorsForBook(book.getBookId(),
                authors -> {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            showAuthorsDialog(book, authors);
                        }
                    });
                },
                error -> {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte hämta författare: " + error.getMessage(), Alert.AlertType.ERROR);
                        }
                    });
                });
    }

    private void showAuthorsDialog(Book book, List<Author> authors) {
        StringBuilder sb = new StringBuilder();
        sb.append("Författare för: ").append(book.getTitle()).append("\n\n");

        for (Author author : authors) {
            sb.append(". ").append(author.getName()).append("\n");
            sb.append("  Ålder: ").append(author.getAge()).append(" år\n");
            sb.append("  Nationalitet: ").append(author.getNationality()).append("\n\n");
        }

        if (authors.isEmpty()) {
            sb.append("Inga författare registrerade för denna bok.");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Författare");
        alert.setHeaderText(book.getTitle());
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }
}