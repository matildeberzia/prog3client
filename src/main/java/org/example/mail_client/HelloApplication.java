package org.example.mail_client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.mail_client.model.UserSession;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HelloApplication extends Application {
    private static final int NUM_THREAD = 3;

    @Override
    public void start(Stage stage) throws IOException {
        SceneManager.init(stage);
        stage.setTitle("Welcome to Mail Client");
        SceneManager.switchScene("hello-view.fxml");
        stage.show();

        Thread serverThread = new Thread(this::handleNewMail);
        serverThread.start();

        Thread connectionChecker = new Thread(this::checkServerConnection);
        connectionChecker.start();
    }


    private void handleNewMail() {
        ExecutorService exec = Executors.newFixedThreadPool(NUM_THREAD);

        try {
            ServerSocket serverSocket = new ServerSocket(0);
            int assignedPort = serverSocket.getLocalPort();
            UserSession.setAssignedPort(assignedPort);

            System.out.println("Server started, listening on port " + assignedPort);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                exec.execute(new NewMailRunnable(clientSocket));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void checkServerConnection() {
        while (true) {
            try (Socket socket = new Socket("localhost", 1234)) {

                javafx.application.Platform.runLater(() ->
                        UserSession.setServerOnline(true)
                );

            } catch (IOException e) {

                javafx.application.Platform.runLater(() ->
                        UserSession.setServerOnline(false)
                );
            }

            try {
                Thread.sleep(3000); // ogni 3 secondi
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
