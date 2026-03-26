package org.example.mail_client.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import org.example.mail_client.FileCommunication;
import org.example.mail_client.Session;
import org.example.mail_client.SceneManager;
import org.example.mail_client.model.Mail;
import org.example.mail_client.model.User;
import org.example.mail_client.model.UserSession;

import java.io.*;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class LoginController implements Session {
    UserSession userSession;
    private static final int RETRY_DELAY_MS = 2000;

    @FXML
    private TextArea writingArea;

    @FXML
    private Label checkGrammar;

    @FXML
    private Label serverConnection;

    @FXML
    protected void login() {
        boolean connected = true;
        boolean notDone = true;

        if(!Mail.correctAddress(writingArea.getText())){
            writingArea.clear();
            checkGrammar.setWrapText(true);
            checkGrammar.setPrefWidth(450);
            checkGrammar.setText("L'indirizzo di posta inserito è di un formato non valido!");
            checkGrammar.setStyle("-fx-text-fill: red;");
            return;
        }

        while(connected && notDone) {
            try {
                String nomeHost = InetAddress.getLocalHost().getHostName();
                Socket s = new Socket(nomeHost, 8189);

                try {
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    DataInputStream in = new DataInputStream(s.getInputStream());


                    out.writeUTF("LOGIN:" + writingArea.getText() + ":" +  UserSession.getAssignedPort());
                    out.flush();

                    String serverResponse = in.readUTF();
                    notDone = false;
                    if (serverResponse.equals("ERROR:Email address doesn't exist!")) {
                        checkGrammar.setWrapText(true);
                        checkGrammar.setPrefWidth(450);
                        checkGrammar.setText("L'indirizzo selezionato non esiste");
                        checkGrammar.setStyle("-fx-text-fill: red;");
                        writingArea.clear();
                    } else {
                        User myCurrUser = FileCommunication.jsonToUserFromContent(serverResponse);
                        userSession.setLoggedUser(myCurrUser);
                        SceneManager.switchScene("inbox.fxml");
                    }
                } finally {
                    s.close();
                }
            } catch (UnknownHostException e) {
                System.err.println("Host non trovato: " + e.getMessage());
                connected = false;
                sleepTime();

            } catch (ConnectException e) {
                System.err.println("Impossibile connettersi al server (porta 8189)");
                connected = false;
                sleepTime();

            } catch (IOException e) {
                System.err.println("Errore di comunicazione I/O");
                e.printStackTrace();
                connected = false;
                sleepTime();
            }
        }
        writingArea.clear();
    }

    @Override
    public void init() {
        serverConnection.textProperty().bind(
                Bindings.when(UserSession.serverOnlineProperty())
                        .then("ON")
                        .otherwise("OFF")
        );
    }

    @Override
    public void setSession(UserSession session) {
        this.userSession = session;
    }

    private void sleepTime(){
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
