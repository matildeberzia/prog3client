package org.example.mail_client;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import org.example.mail_client.model.Mail;
import org.example.mail_client.model.User;
import org.example.mail_client.model.UserSession;
import com.google.gson.Gson;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;

public class HelloController implements Session {
    UserSession userSession;

    @FXML
    private TextArea writingArea;

    @FXML
    private Label checkGrammar;

    @FXML
    protected void login() {
        while(!Mail.correctAddress(writingArea.getText())){
            writingArea.clear();
            checkGrammar.setText("L'indirizzo di posta inserito è di un formato non valido!");
        }

        try {
            String nomeHost = InetAddress.getLocalHost().getHostName();
            Socket s = new Socket(nomeHost, 8189);

            try{
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
                DataInputStream in = new DataInputStream(s.getInputStream());


                out.writeUTF(writingArea.getText());
                out.flush();

                Gson gson = new Gson();
                String json = in.readUTF();

                User myCurrUser = gson.fromJson(json, User.class);

                //User myCurrUser = (User) in.readObject();
                if(myCurrUser==null){
                     checkGrammar.setText("L'indirizzo selezionato non esiste");
                     writingArea.clear();
                }else {
                    userSession.setLoggedUser(myCurrUser);
                    SceneManager.switchScene("main_view.fxml");
                }
            }finally {
                s.close();
            }
        }catch (IOException e) {
            e.printStackTrace(); //faccio le eccezioni in modo sensato
        }

        writingArea.clear();
    }

    @Override
    public void init() {

    }

    @Override
    public void setSession(UserSession session) {
        this.userSession = session;
    }
}
