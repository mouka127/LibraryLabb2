package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.*;
import ahmedmax.labb4.librarylabb2.model.SearchMode;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.util.List;


/**
 * The main pane for the view, extending VBox and including the menus. An
 * internal BorderPane holds the TableView for books and a search utility.
 *
 * @author anderslm@kth.se
 */
public class BooksPane extends VBox {

    private TableView<Book> booksTable;
    private ObservableList<Book> booksInTable; // the data backing the table view

    private ComboBox<SearchMode> searchModeBox;
    private TextField searchField;
    private Button searchButton;

    private MenuBar menuBar;

    private final LibController controller;

    public BooksPane(BooksDbInterface booksDb) {
        this.controller = new LibController(booksDb, this);
        this.init(controller);
        this.controller.initializeEventHandlers();
    }

    /**
     * Display a new set of books, e.g. from a database select, in the
     * booksTable table view.
     *
     * @param books the books to display
     */
    public void displayBooks(List<Book> books) {
        booksInTable.clear();
        booksInTable.addAll(books);
        controller.connectToDatabase();
    }

    /**
     * Notify user on input error or exceptions.
     *
     * @param msg  the message
     * @param type types: INFORMATION, WARNING et c.
     */
    public void showAlertAndWait(String msg, Alert.AlertType type) {
        // types: INFORMATION, WARNING et c.
        Alert alert = new Alert(type, msg);
        alert.showAndWait();
    }

    void init(LibController controller) {

        booksInTable = FXCollections.observableArrayList();

        initBooksTable();
        initSearchView();
        initMenus();

        FlowPane bottomPane = new FlowPane();
        bottomPane.setHgap(10);
        bottomPane.setPadding(new Insets(10));
        bottomPane.getChildren().addAll(new Label("Sök efter: "), searchModeBox, searchField, searchButton);

        BorderPane mainPane = new BorderPane();
        mainPane.setCenter(booksTable);
        mainPane.setBottom(bottomPane);
        mainPane.setPadding(new Insets(10));

        this.getChildren().addAll(menuBar, mainPane);
        VBox.setVgrow(mainPane, Priority.ALWAYS);
    }

    private void initBooksTable() {
        booksTable = new TableView<>();
        booksTable.setEditable(false); // don't allow user updates (yet)
        booksTable.setPlaceholder(new Label("No rows to display"));

        // define columns
        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        TableColumn<Book, String> authorsCol = new TableColumn<>("Författare");
        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        TableColumn<Book, String> publisherCol = new TableColumn<>("Förlag");
        TableColumn<Book, Double> ratingCol = new TableColumn<>("Betyg");

        booksTable.getColumns().addAll(titleCol, authorsCol, isbnCol, publisherCol, ratingCol);
        // give title column some extra space
        titleCol.prefWidthProperty().bind(booksTable.widthProperty().multiply(0.3));
        authorsCol.prefWidthProperty().bind(booksTable.widthProperty().multiply(0.25));

        // define how to fill data for each cell,
        // get values from Book properties
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorsCol.setCellValueFactory(cell -> {
            Book book = cell.getValue();
            return new javafx.beans.property.SimpleStringProperty(book.getAuthorAsString());
        });
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        publisherCol.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));

        // associate the table view with the data
        booksTable.setItems(booksInTable);

        booksTable.setRowFactory(tv -> {
            TableRow<Book> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showBookDetails(row.getItem());
                }
            });
            return row;
        });
    }

    private void initSearchView() {
        searchField = new TextField();
        searchField.setPromptText("Sökterm...");
        searchField.setMinWidth(200);

        searchModeBox = new ComboBox<>();
        searchModeBox.getItems().addAll(SearchMode.values());
        searchModeBox.setValue(SearchMode.Title);

        searchButton = new Button("Sök");
        searchButton.setDefaultButton(true);
    }

    private void initMenus() {
        Menu fileMenu = new Menu("Arkiv");
        MenuItem exitItem = new MenuItem("Avsluta");

        MenuItem connectItem = new MenuItem("Anslut till databas");

        MenuItem disconnectItem = new MenuItem("Koppla från databas");
        fileMenu.getItems().addAll(connectItem, disconnectItem, new SeparatorMenuItem(), exitItem);

        Menu bookMenu = new Menu("Bok");
        MenuItem addItem = new MenuItem("Lägg till ny bok");
        MenuItem rateItem = new MenuItem("Betygsätt vald bok");
        MenuItem detailsItem = new MenuItem("Visa författardetaljer");

        bookMenu.getItems().addAll(addItem, rateItem, detailsItem);

        menuBar = new MenuBar();
        menuBar.getMenus().addAll(fileMenu, bookMenu);
    }
    private void showBookDetails(Book book) {
        StringBuilder details = new StringBuilder();
        details.append("Titel: ").append(book.getTitle()).append("\n");
        details.append("ISBN: ").append(book.getIsbn()).append("\n");
        details.append("Förlag: ").append(book.getPublisher()).append("\n");
        details.append("Betyg: ").append(String.format("%.1f", book.getRating())).append("\n");

        if (!book.getAuthors().isEmpty()) {
            details.append("Författare: ").append(book.getAuthorAsString()).append("\n");
        }

        if (!book.getGenres().isEmpty()) {
            details.append("Genrer: ");
            for (int i = 0; i < book.getGenres().size(); i++) {
                details.append(book.getGenres().get(i));
                if (i < book.getGenres().size() - 1) {
                    details.append(", ");
                }
            }
        }

        showAlertAndWait(details.toString(), Alert.AlertType.INFORMATION);
    }

    protected void addEventHandlers(){
        searchButton.setOnAction(e->{
            String searchFor = searchField.getText();
            SearchMode mode = searchModeBox.getValue();
            controller.onSearchSelected(searchFor, mode);
        });

        getConnectItem().setOnAction(e->controller.connectToDatabase());
        getDisconnectItem().setOnAction(e->controller.disconnectFromDatabase());
        getExitItem().setOnAction(e->{
            controller.disconnectFromDatabase();
            System.exit(0);
        });

        getAddItem().setOnAction(e -> new AddBookDialog(controller, this::refreshSearch).showAndWait());
        getRateItem().setOnAction(e->{
            Book selected = booksTable.getSelectionModel().getSelectedItem();
            if (selected!=null){
                new RateBookDialog(controller, selected, this::refreshSearch).showAndWait();
            } else{
                showAlertAndWait("Välj en bok först!", Alert.AlertType.WARNING);
            }
        });

        getDetailsItem().setOnAction(e -> {
            Book selected = booksTable.getSelectionModel().getSelectedItem();
            if (selected!=null){
                controller.showBookDetailsWithAuthors(selected);
            } else {
                showAlertAndWait("Välj en bok först!", Alert.AlertType.WARNING);
            }
        });
    }

    protected Menu getFileMenuBar(){
        return menuBar.getMenus().get(0);
    }

    protected MenuItem getConnectItem(){
        return getFileMenuBar().getItems().get(0);
    }

    protected MenuItem getDisconnectItem(){
        return getFileMenuBar().getItems().get(1);
    }

    protected MenuItem getExitItem(){
        return getFileMenuBar().getItems().get(3);
    }

    protected Menu getBookMenu(){
        return menuBar.getMenus().get(1);
    }

    protected MenuItem getAddItem(){
        return getBookMenu().getItems().get(0);
    }

    protected MenuItem getRateItem(){
        return getBookMenu().getItems().get(1);
    }

    protected MenuItem getDetailsItem(){
        return getBookMenu().getItems().get(2);
    }

    private void refreshSearch() {
        if (!searchField.getText().isEmpty()) {
            searchButton.fire();
        }
    }
}