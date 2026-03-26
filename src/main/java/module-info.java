module org.example.mail_client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.graphics;
    requires com.google.gson;
    requires javafx.base;
    opens org.example.mail_client.controller to javafx.fxml;

    opens org.example.mail_client.model to javafx.fxml, com.google.gson, javafx.base;


    opens org.example.mail_client to javafx.fxml;
    exports org.example.mail_client;
}