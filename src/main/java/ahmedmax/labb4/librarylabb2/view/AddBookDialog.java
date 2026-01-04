package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.Author;
import ahmedmax.labb4.librarylabb2.model.Book;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

public class AddBookDialog extends Dialog<Void> {

    public AddBookDialog(LibController controller, Runnable onSuccess){
        setTitle("Lägg till ny bok");
        setHeaderText("Fyll i om den nya boken");

        TextField titleField = new TextField();
        titleField.setPromptText("Titel");

        TextField isbnField = new TextField();
        isbnField.setPromptText("ISBN");

        TextField publisherField = new TextField();
        publisherField.setPromptText("Förlag");

        ListView<Author> authorListView = new ListView<>();
        authorListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        authorListView.setPrefHeight(100);

        ListView<String> genreListView = new ListView<>();
        genreListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        genreListView.setPrefHeight(100);

        controller.getAllAuthors(
                authors -> {
                    authorListView.setItems(FXCollections.observableArrayList(authors));
                },
                err -> showError("Kunde inte hämta författare: " + err.getMessage())
        );

        controller.getAllGenres(
                genres -> {
                    genreListView.setItems(FXCollections.observableArrayList(genres));
                },
                err -> showError("Kunde inte hämta genrer: " + err.getMessage())
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.addRow(0, new Label("Titel:"), titleField);
        grid.addRow(1, new Label("ISBN:"), isbnField);
        grid.addRow(2, new Label("Förlag:"), publisherField);
        grid.addRow(3, new Label("Författare:"), authorListView);
        grid.addRow(4, new Label("Genrer:"), genreListView);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(btn -> {
            if (btn == ButtonType.OK){
                String title = titleField.getText().trim();
                String isbn = isbnField.getText().trim();
                String publisher = publisherField.getText().trim();

                // Validera input
                if (title.isEmpty() || isbn.isEmpty()){
                    showError("Du måste ange både titel och ISBN");
                    return null;
                }

                // Hämta valda författar-IDs
                List<Integer> authorIds = new ArrayList<>();
                for (Author a : authorListView.getSelectionModel().getSelectedItems()){
                    authorIds.add(a.getAuthorID());
                }

                if (authorIds.isEmpty()) {
                    showError("Du måste välja minst en författare");
                    return null;
                }

                // Hämta valda genrer (NAMN)
                List<String> selectedGenreNames = new ArrayList<>(
                        genreListView.getSelectionModel().getSelectedItems()
                );

                if (selectedGenreNames.isEmpty()) {
                    showError("Du måste välja minst en genre");
                    return null;
                }

                // DEBUG
                System.out.println("DEBUG AddBookDialog: authorIds=" + authorIds);
                System.out.println("DEBUG AddBookDialog: selectedGenreNames=" + selectedGenreNames);

                // Skapa Book-objekt
                Book newBook = new Book(isbn, title);
                newBook.setPublisher(publisher);
                newBook.setRating(0.0);

                // Konvertera genre-namn till genre-IDs
                List<Integer> genreIds = new ArrayList<>();

                // Använd en counter för att vänta på alla genre ID-hämtningar
                final int[] pendingGenres = {selectedGenreNames.size()};
                final boolean[] hasError = {false};

                for (String genreName : selectedGenreNames) {
                    controller.getGenreId(genreName,
                            genreId -> {
                                if (genreId != -1) {
                                    genreIds.add(genreId);
                                    System.out.println("DEBUG: Genre '" + genreName + "' -> ID: " + genreId);
                                } else {
                                    System.err.println("ERROR: Genre not found: " + genreName);
                                    hasError[0] = true;
                                }

                                pendingGenres[0]--;

                                // När alla genre-IDs är hämtade, lägg till boken
                                if (pendingGenres[0] == 0) {
                                    if (hasError[0] || genreIds.isEmpty()) {
                                        showError("Kunde inte hitta alla valda genrer");
                                        return;
                                    }

                                    System.out.println("DEBUG: Final genreIds to send: " + genreIds);

                                    // Nu har vi alla genre-IDs, lägg till boken
                                    controller.addBook(newBook, authorIds, genreIds,
                                            () -> {
                                                showInfo("Boken tillagd!");
                                                onSuccess.run();
                                            },
                                            err -> showError("Kunde inte lägga till bok: " + err.getMessage())
                                    );
                                }
                            },
                            err -> {
                                showError("Kunde inte hämta genre-ID: " + err.getMessage());
                            }
                    );
                }
            }
            return null;
        });
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.showAndWait();
    }

    private void showInfo(String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.showAndWait();
    }
}