package org.example.mail_client.controller;

import com.google.gson.Gson;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import org.example.mail_client.FileCommunication;
import org.example.mail_client.SceneManager;
import org.example.mail_client.Session;
import org.example.mail_client.model.Mail;
import org.example.mail_client.model.UserSession;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WriteMailController implements Session {
    private static final int RETRY_DELAY_MS = 2000;

    private UserSession userSession;
    @FXML
    private TextField title;

    @FXML
    private TextArea description;

    @FXML
    private TextField destinationAddressesField;

    @FXML
    private Label destinationAddressesInfo;

    @FXML
    private Label destinationAddressesLabel;

    @FXML
    private Label missingTitle;

    @FXML
    private Label missingDescription;

    @FXML
    private Label wrongAddresses;

    @FXML
    private Label replyTitle;

    @FXML
    private Label replyDescription;

    @FXML
    private Label serverConnection;

    @Override
    public void init(){
        if(userSession.isReply()){
            destinationAddressesLabel.setText(userSession.getCurrentMail().getWriterAddress());
            destinationAddressesInfo.setText("");
            destinationAddressesField.setVisible(false);
            replyTitle.setText(userSession.getCurrentMail().getTitle());
            replyDescription.setText(userSession.getCurrentMail().getDescription());
            description.setPrefSize(500, 100);
        }else if(userSession.isReplyAll()){
            destinationAddressesLabel.setText(
                            String.join(", ", userSession.getCurrentMail().getAddressee())
                            + " - "
                            + userSession.getCurrentMail().getTitle());
            destinationAddressesInfo.setText("");
            destinationAddressesField.setVisible(false);
            replyTitle.setText(userSession.getCurrentMail().getTitle());
            replyDescription.setText(userSession.getCurrentMail().getDescription());
            description.setPrefSize(500, 100);
        }else if(userSession.isForward()){
            destinationAddressesLabel.setText("");
            title.setText(userSession.getCurrentMail().getTitle());
            description.setText(userSession.getCurrentMail().getDescription());
            replyTitle.setText("");
            replyDescription.setText("");
        }else{
            destinationAddressesLabel.setText("");
            replyTitle.setText("");
            replyDescription.setText("");
        }

        serverConnection.textProperty().bind(
                Bindings.when(UserSession.serverOnlineProperty())
                        .then("ON")
                        .otherwise("OFF")
        );
    }

    public void sendMail(){
        boolean connected = true;
        boolean notDone = true;

        if(!passAllControls()){
            return;
        }
        missingTitle.setText("");
        missingDescription.setText("");
        wrongAddresses.setText("");


        while(connected && notDone) {
            try {
                String nomeHost = InetAddress.getLocalHost().getHostName();
                Socket s = new Socket(nomeHost, 8189);

                try {
                    DataOutputStream out = new DataOutputStream(s.getOutputStream());
                    DataInputStream in = new DataInputStream(s.getInputStream());

                    Mail newMail;
                    if(userSession.isReply()){
                        newMail = new Mail(userSession.getLoggedUser().getAddress(),
                                FXCollections.observableArrayList(userSession.getCurrentMail().getWriterAddress()),
                                        title.getText(), description.getText());
                    }else if(userSession.isReplyAll()){
                        newMail = new Mail(userSession.getLoggedUser().getAddress(),
                                FXCollections.observableArrayList(userSession.getCurrentMail().getAddressee()),
                                title.getText(), description.getText());
                    }else if(userSession.isForward()){
                        newMail = new Mail(userSession.getLoggedUser().getAddress(), FXCollections.observableArrayList(
                                Arrays.stream(destinationAddressesField.getText().split(","))
                                        .map(String::trim)
                                        .filter(str -> !str.isEmpty())
                                        .toList()
                        ), userSession.getCurrentMail().getTitle(), userSession.getCurrentMail().getDescription());
                    }else {
                         newMail = new Mail(userSession.getLoggedUser().getAddress(), FXCollections.observableArrayList(
                                Arrays.stream(destinationAddressesField.getText().split(","))
                                        .map(String::trim)
                                        .filter(str -> !str.isEmpty())
                                        .toList()
                        ), title.getText(), description.getText());
                    }
                    out.writeUTF("SEND: " + FileCommunication.mailToJson(newMail));
                    out.flush();

                    String emailResponse = in.readUTF();
                    if(!(emailResponse.isEmpty())){
                        wrongAddresses.setText("The following addresses don't exist: " + emailResponse);
                        return;
                    }
                    notDone = false;

                } catch (IOException e) {
                    System.err.println("Errore di comunicazione I/O");
                    e.printStackTrace();
                    connected = false;
                    sleepTime();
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
            //connessione con il server che riceve la new Mail e deve restituire se gli address esistono o no
            //model non deve memorizzare nulla
            //torno alla schermata di inbox


        if(userSession.isReply() || userSession.isReplyAll() || userSession.isForward()){
            userSession.setReply(false);
            userSession.setReplyAll(false);
            userSession.setForward(false);
            System.out.println("Sono una mail di reply, replyAll o forward!");
            SceneManager.switchScene("open_mail.fxml");
        }else{
            SceneManager.switchScene("inbox.fxml");
        }
    }

    static private boolean correctAddresses(List<String> addresses){
        if(addresses.isEmpty()){
            return false;
        }
        for(String address : addresses){
            if(!Mail.correctAddress(address)){
                return false;
            }
        }
        return true;
    }

    public void deleteMail(){
        if(userSession.isReply() || userSession.isReplyAll() || userSession.isForward()){
            userSession.setReply(false);
            userSession.setReplyAll(false);
            userSession.setForward(false);
            System.out.println("Sono una mail di reply, replyAll o forward!");
            SceneManager.switchScene("open_mail.fxml");
        }else{
            SceneManager.switchScene("inbox.fxml");
        }
    }

    public boolean passAllControls(){
        String addresses = destinationAddressesField.getText();

        List<String> addressesList = Arrays.stream(addresses.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        boolean returnValue= true;
        if (title.getText().isEmpty() || title.getText().equals("Mail title")) {
            missingTitle.setText("Missing Title");
            missingTitle.setStyle("-fx-text-fill: red;");
            returnValue = false;
        }
        if (description.getText().isEmpty() || description.getText().equals("Mail description")) {
            missingDescription.setText("Missing Description");
            missingDescription.setStyle("-fx-text-fill: red;");
            returnValue = false;
        }
        if (!correctAddresses(addressesList) && !userSession.isReply() && !userSession.isReplyAll()) {
            wrongAddresses.setText("Address is empty or one of the address sintax is wrong");
            wrongAddresses.setStyle("-fx-text-fill: red;");
            returnValue = false;

        }
        return returnValue;
    }

    @Override
    public void setSession(UserSession session){
        this.userSession=session;
    }


    private void sleepTime(){
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }


}


