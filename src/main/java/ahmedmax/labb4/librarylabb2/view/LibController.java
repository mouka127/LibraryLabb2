package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;

import static javafx.scene.control.Alert.AlertType.*;

public class LibController {

    private final BooksPane booksView;
    private final BooksDbInterface booksDb;
    private ObservableList<Author> allAuthors = FXCollections.observableArrayList();
    private ObservableList<Genre> allGenres = FXCollections.observableArrayList();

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
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            if (success) {
                                booksView.showAlertAndWait("Ansluten till databasen", INFORMATION);
                            } else {
                                booksView.showAlertAndWait("Kunde inte ansluta", ERROR);
                            }
                        }
                    });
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
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            booksView.showAlertAndWait("Frånkopplad från databasen", INFORMATION);
                        }
                    });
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
                                Platform.runLater(new Runnable() {
                                    public void run() {
                                        booksView.showAlertAndWait("Ange giltig decimaltal för rating", ERROR);
                                    }
                                });
                                return;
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

    public void loadAuthorsAndGenresForDialog() {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<Author> authors = booksDb.getAllAuthors();
                    List<Genre> genres = booksDb.getAllGenres();

                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.updateAuthorsList(authors);
                            booksView.updateGenresList(genres);
                            booksView.onAuthorsAndGenresLoaded();
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte ladda data: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };
        Thread worker = new Thread(task);
        worker.start();
    }

    public void getAuthorsForBook(int bookId) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    List<Author> authors = booksDb.getAuthorsForBook(bookId);
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAuthorsForBook(authors);
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte hämta författare för boken: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void addBook(Book book, List<Integer> authorIds, List<Genre> genres) {
        Runnable task = new Runnable() {
            public void run() {
                try {
                    boolean success = booksDb.addBook(book, authorIds, genres);
                    Platform.runLater(new Runnable() {
                        public void run() {
                            if (success) {
                                booksView.showAlertAndWait("Bok tillagd!", INFORMATION);
                                String currentSearch = booksView.getSearchFieldText();
                                if (currentSearch != null && !currentSearch.trim().isEmpty()) {
                                    booksView.triggerSearch();
                                }
                            } else {
                                booksView.showAlertAndWait("Kunde inte lägga till bok", ERROR);
                            }
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte lägga till bok: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void rateBook(int bookId, double rating) { // Ändra från int till double
        Runnable task = new Runnable() {
            public void run() {
                try {
                    boolean success = booksDb.rateBook(bookId, rating); // Skicka double
                    Platform.runLater(new Runnable() {
                        public void run() {
                            if (success) {
                                booksView.showAlertAndWait("Betyg satt!", INFORMATION);
                                String currentSearch = booksView.getSearchFieldText();
                                if (currentSearch != null && !currentSearch.trim().isEmpty()) {
                                    booksView.triggerSearch();
                                }
                            } else {
                                booksView.showAlertAndWait("Kunde inte sätta betyg", ERROR);
                            }
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        public void run() {
                            booksView.showAlertAndWait("Kunde inte sätta betyg: " + e.getMessage(), ERROR);
                        }
                    });
                }
            }
        };

        Thread worker = new Thread(task);
        worker.start();
    }

    public void showBookDetailsWithAuthors(Book book) {
        getAuthorsForBook(book.getBookId());
    }

    public ObservableList<Author> getAllAuthorsList() {
        return allAuthors;
    }

    public ObservableList<Genre> getAllGenresList() {
        return allGenres;
    }
}