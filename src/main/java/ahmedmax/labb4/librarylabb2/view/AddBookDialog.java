package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.Author;
import ahmedmax.labb4.librarylabb2.model.Book;
import ahmedmax.labb4.librarylabb2.model.Genre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

public class AddBookDialog extends Dialog<Void> {

    private ObservableList<Author> authorsList;
    private ObservableList<Genre> genresList;

    public AddBookDialog(LibController controller, ObservableList<Author> authors, ObservableList<Genre> genres){
        this.authorsList = authors;
        this.genresList = genres;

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
        authorListView.setItems(authorsList);

        ListView<Genre> genreListView = new ListView<>();
        genreListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        genreListView.setPrefHeight(100);
        genreListView.setItems(genresList);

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

                if (title.isEmpty() || isbn.isEmpty()){
                    showError("Du måste ange både titel och ISBN");
                    return null;
                }

                List<Integer> authorIds = new ArrayList<>();
                for (Author a : authorListView.getSelectionModel().getSelectedItems()){
                    authorIds.add(a.getAuthorID());
                }

                if (authorIds.isEmpty()) {
                    showError("Du måste välja minst en författare");
                    return null;
                }

                List<Genre> selectedGenres = new ArrayList<>(
                        genreListView.getSelectionModel().getSelectedItems()
                );

                if (selectedGenres.isEmpty()) {
                    showError("Du måste välja minst en genre");
                    return null;
                }

                Book newBook = new Book(isbn, title);
                newBook.setPublisher(publisher);
                newBook.setRating(0.0);

                controller.addBook(newBook, authorIds, selectedGenres);
            }
            return null;
        });
    }

    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.showAndWait();
    }
}