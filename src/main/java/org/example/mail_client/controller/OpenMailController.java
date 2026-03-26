package org.example.mail_client.controller;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import org.example.mail_client.SceneManager;
import org.example.mail_client.Session;
import org.example.mail_client.model.UserSession;

import javafx.scene.control.Label;

public class OpenMailController implements Session {

    private UserSession userSession;

    @FXML
    private Label title;

    @FXML
    private Label senderMail;

    @FXML
    private Label mailDescription;

    @FXML
    private Label otherReceiverAddresses;

    @FXML
    private Label serverConnection;


    @Override
    public void init(){
        senderMail.textProperty().bind(userSession.getCurrentMail().writerAddressProperty());
        title.textProperty().bind(userSession.getCurrentMail().titleProperty());
        mailDescription.textProperty().bind(userSession.getCurrentMail().descriptionProperty());
        otherReceiverAddresses.textProperty().bind(
                Bindings.createStringBinding(
                        () -> String.join(", ", userSession.getCurrentMail().getAddressee()),
                        userSession.getCurrentMail().addresseeProperty()
                )
        );

        serverConnection.textProperty().bind(
                Bindings.when(UserSession.serverOnlineProperty())
                        .then("ON")
                        .otherwise("OFF")
        );
    }

    public void onCloseMailButtonClick(){
        userSession.setReply(false);
        userSession.setReplyAll(false);
        userSession.setForward(false);
        SceneManager.switchScene("inbox.fxml");
    }

    public void onReplyButtonClick(){
        userSession.setReply(true);
        SceneManager.switchScene("write_mail.fxml");
    }

    public void onReplyAllButtonClick(){
        userSession.setReplyAll(true);
        SceneManager.switchScene("write_mail.fxml");
    }

    public void onForwardButtonClick(){
        userSession.setForward(true);

        SceneManager.switchScene("write_mail.fxml");
    }

    public void onDeleteButtonClick(){
        //devo però eliminare la mail sia da inbox facendo remove sia chiedendo al server di toglierla
        userSession.getLoggedUser().getInbox().remove(userSession.getCurrentMail());
        SceneManager.switchScene("inbox.fxml");
    }


    @Override
    public void setSession(UserSession session) {
        this.userSession=session;
    }
}
