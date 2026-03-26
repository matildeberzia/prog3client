package org.example.mail_client;

import javafx.application.Platform;
import org.example.mail_client.model.Mail;
import org.example.mail_client.model.User;
import org.example.mail_client.model.UserSession;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.Socket;
import java.net.UnknownHostException;

public class NewMailRunnable implements Runnable{
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;


    public NewMailRunnable(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            String mailString = in.readUTF();
            System.out.println(mailString);
            Mail mail = FileCommunication.jsonToMail(mailString);


            User user= SceneManager.getSession().getLoggedUser();
            //user.setId(mail);
            Platform.runLater(() -> {
                // codice che modifica UI o ObservableList collegata alla UI
                user.addMail(mail);
            });
            System.out.println("user post mail aggiunta:" + FileCommunication.userToJson(user) );
            //user.addEndMail(mail);

        }catch (UnknownHostException e) {
            System.err.println("Host not found: " + e.getMessage());
        } catch (ConnectException e) {
            System.err.println("Impossible connection to client");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}
