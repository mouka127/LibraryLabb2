package ahmedmax.labb4.librarylabb2.view;

import ahmedmax.labb4.librarylabb2.model.*;
import ahmedmax.labb4.librarylabb2.model.SearchMode;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.util.List;

public class BooksPane extends VBox {

    private TableView<Book> booksTable;
    private ObservableList<Book> booksInTable;
    private ObservableList<Author> allAuthors = FXCollections.observableArrayList();
    private ObservableList<Genre> allGenres = FXCollections.observableArrayList();

    // Lägg till dessa variabler
    private boolean authorsAndGenresLoaded = false;
    private boolean dialogWaitingToShow = false;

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

    public void displayBooks(List<Book> books) {
        booksInTable.clear();
        booksInTable.addAll(books);
    }

    public void showAlertAndWait(String msg, Alert.AlertType type) {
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
        booksTable.setEditable(false);
        booksTable.setPlaceholder(new Label("No rows to display"));

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        TableColumn<Book, String> authorsCol = new TableColumn<>("Författare");
        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        TableColumn<Book, String> publisherCol = new TableColumn<>("Förlag");
        TableColumn<Book, Double> ratingCol = new TableColumn<>("Betyg");

        booksTable.getColumns().addAll(titleCol, authorsCol, isbnCol, publisherCol, ratingCol);
        titleCol.prefWidthProperty().bind(booksTable.widthProperty().multiply(0.3));
        authorsCol.prefWidthProperty().bind(booksTable.widthProperty().multiply(0.25));

        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorsCol.setCellValueFactory(cell -> {
            Book book = cell.getValue();
            return new javafx.beans.property.SimpleStringProperty(book.getAuthorAsString());
        });
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        publisherCol.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));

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
            List<Genre> genres = book.getGenres();
            for (int i = 0; i < genres.size(); i++) {
                details.append(genres.get(i).getName());
                if (i < genres.size() - 1) {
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

        getAddItem().setOnAction(e -> {
            if (!authorsAndGenresLoaded) {
                dialogWaitingToShow = true;
                controller.loadAuthorsAndGenresForDialog();
                showAlertAndWait("Laddar författare och genrer...", Alert.AlertType.INFORMATION);
            } else {
                showAddBookDialog();
            }
        });

        getRateItem().setOnAction(e->{
            Book selected = booksTable.getSelectionModel().getSelectedItem();
            if (selected!=null){
                new RateBookDialog(controller, selected).showAndWait();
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

    // Lägg till dessa hjälpmetoder
    public void onAuthorsAndGenresLoaded() {
        authorsAndGenresLoaded = true;
        if (dialogWaitingToShow) {
            dialogWaitingToShow = false;
            showAddBookDialog();
        }
    }

    private void showAddBookDialog() {
        AddBookDialog dialog = new AddBookDialog(controller, allAuthors, allGenres);
        dialog.showAndWait();
    }

    public void updateAuthorsList(List<Author> authors) {
        allAuthors.clear();
        allAuthors.addAll(authors);
    }

    public void updateGenresList(List<Genre> genres) {
        allGenres.clear();
        allGenres.addAll(genres);
    }

    public void showAuthorsForBook(List<Author> authors) {
        if (authors != null && !authors.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Författare för den valda boken:\n\n");
            for (Author author : authors) {
                sb.append("• ").append(author.getName()).append("\n");
                sb.append("  Ålder: ").append(author.getAge()).append(" år\n");
                sb.append("  Nationalitet: ").append(author.getNationality()).append("\n\n");
            }
            showAlertAndWait(sb.toString(), Alert.AlertType.INFORMATION);
        } else {
            showAlertAndWait("Inga författare hittades för denna bok.", Alert.AlertType.INFORMATION);
        }
    }

    public void handleGenreIdLoaded(int genreId, String name) {
        System.out.println("Genre ID för " + name + ": " + genreId);
    }

    public String getSearchFieldText() {
        return searchField.getText();
    }

    public void triggerSearch() {
        refreshSearch();
    }

    public void refreshSearch() { // Ta bort private
        if (!searchField.getText().isEmpty()) {
            searchButton.fire();
        }
    }

    // Menu accessor methods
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
}