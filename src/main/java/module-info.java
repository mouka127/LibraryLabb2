module ahmedmax.labb4.librarylabb2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.mongodb.driver.sync.client;
    requires org.mongodb.bson;
    requires org.mongodb.driver.core;
    requires java.sql;
    requires java.desktop;

    // Öppna model-paketet för JavaFX reflection
    opens ahmedmax.labb4.librarylabb2.model to javafx.base;
    opens ahmedmax.labb4.librarylabb2.view to javafx.fxml;

    exports ahmedmax.labb4.librarylabb2;
    exports ahmedmax.labb4.librarylabb2.view;
}