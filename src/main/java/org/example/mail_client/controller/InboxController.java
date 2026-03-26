package org.example.mail_client.controller;

import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import org.example.mail_client.FileCommunication;
import org.example.mail_client.SceneManager;
import org.example.mail_client.Session;
import org.example.mail_client.model.Mail;
import org.example.mail_client.model.UserSession;

import javafx.scene.control.Label;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class InboxController implements Session {
    private UserSession userSession;
    private static final int RETRY_DELAY_MS = 2000;

    @FXML
    private Label userAddress;

    @FXML
    private Label newMailNotification;

    @FXML
    private ListView<Mail> inbox;

    @FXML
    private Label serverConnection;


    @Override
    public void init(){
        newMailNotification.setText("");
        userAddress.textProperty().bind(userSession.getLoggedUser().addressProperty());
        inbox.setItems(userSession.getLoggedUser().getInbox());

        inbox.setCellFactory(param -> new ListCell<Mail>() {
            @Override
            protected void updateItem(Mail mail, boolean empty) {
                super.updateItem(mail, empty);
                if (empty || mail == null) {
                    setText(null);
                } else {
                    setText(mail.getWriterAddress() + " - " + mail.getTitle());
                    setStyle(mail.isViewed() ? "" : "-fx-font-weight: bold;");
                }
            }
        });

        inbox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldMail, newMail) -> {
                    if (newMail != null) {
                        handleMailSelected(newMail);
                    }
                }
        );


        serverConnection.textProperty().bind(
                Bindings.when(UserSession.serverOnlineProperty())
                        .then("ON")
                        .otherwise("OFF")
        );
    }

    public void logOut(){
        boolean connected = true;
        boolean notDone = true;

        while(connected && notDone) {
            try {
                String nomeHost = InetAddress.getLocalHost().getHostName();
                Socket s = new Socket(nomeHost, 8189);

                try {
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());

                    //out.writeUTF("LOGOUT:" + userSession.getLoggedUser().getAddress());
                    System.out.println(FileCommunication.userToJson(userSession.getLoggedUser()));
                    out.writeUTF("LOGOUT: " + FileCommunication.userToJson(userSession.getLoggedUser()));
                    out.flush();
                    notDone = false;

                    SceneManager.switchScene("hello-view.fxml");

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
    }

    public void writeNewMail(){
        SceneManager.switchScene("write_mail.fxml");
    }



    @Override
    public void setSession(UserSession session){
        this.userSession=session;
    }

    private void handleMailSelected(Mail mail) {
        userSession.getLoggedUser().readMailArrived(mail);
        userSession.setCurrentMail(mail);
        SceneManager.switchScene("open_mail.fxml");
    }

    private void sleepTime(){
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
