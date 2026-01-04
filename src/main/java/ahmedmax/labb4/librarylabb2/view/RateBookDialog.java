package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.Book;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class RateBookDialog extends Dialog<Void> {

    public RateBookDialog(LibController controller, Book book, Runnable onSuccess) {
        setTitle("Betygsätt bok");
        setHeaderText("Ge boken ett betyg");

        ComboBox<Integer> ratingBox = new ComboBox<>();
        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.setValue(5);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        grid.addRow(0, new Label("Bok:"), new Label(book.getTitle()));
        grid.addRow(1, new Label("Ditt betyg:"), ratingBox);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                controller.rateBook(book.getBookId(), ratingBox.getValue(),
                        () -> {
                            new Alert(Alert.AlertType.INFORMATION, "Tack för ditt betyg!").show();
                            onSuccess.run();
                        },
                        err -> new Alert(Alert.AlertType.ERROR, "Kunde inte spara betyg").show()
                );
            }
            return null;
        });
    }
}