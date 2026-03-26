package org.example.mail_client;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.mail_client.model.UserSession;

import java.io.IOException;

public class SceneManager {
    private static Stage stage;
    private static UserSession session = new UserSession();


    public static void init(Stage stage) {
        SceneManager.stage = stage;
    }

    public static void switchScene(String fxmlPath) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxmlPath));
            Scene scene = new Scene(fxmlLoader.load());

            Object controller = fxmlLoader.getController();
            if (controller instanceof Session sa) {
                sa.setSession(session);
                sa.init();
            }

            stage.setTitle("Welcome to Mail Client!");
            stage.setScene(scene);
            stage.show();
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static UserSession getSession() {
        return session;
    }


}
