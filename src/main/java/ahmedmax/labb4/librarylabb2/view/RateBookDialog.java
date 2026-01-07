package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.Book;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class RateBookDialog extends Dialog<Void> {

    public RateBookDialog(LibController controller, Book book) {
        setTitle("Betygsätt bok");
        setHeaderText("Ge boken ett betyg (1.0 - 5.0)");

        TextField ratingField = new TextField();
        ratingField.setPromptText("Ange betyg 1.0-5.0");
        ratingField.setText("5.0");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        grid.addRow(0, new Label("Bok:"), new Label(book.getTitle()));
        grid.addRow(1, new Label("Ditt betyg:"), ratingField);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Validera input vid OK-klick
        setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String ratingText = ratingField.getText().trim();
                    double rating = Double.parseDouble(ratingText);

                    if (rating < 1.0 || rating > 5.0) {
                        showError("Betyget måste vara mellan 1.0 och 5.0");
                        return null;
                    }

                    // Avrunda till en decimal
                    rating = Math.round(rating * 10.0) / 10.0;

                    controller.rateBook(book.getBookId(), rating);
                } catch (NumberFormatException e) {
                    showError("Ange ett giltigt decimaltal (t.ex. 4.5)");
                    return null;
                }
            }
            return null;
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.showAndWait();
    }
}