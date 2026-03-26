package org.example.mail_client.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class UserSession {
    private User loggedUser;
    private Mail currentMail = null;
    private boolean reply = false;
    private boolean replyAll = false;
    private boolean forward = false;
    private static int assignedPort = 0;
    private static BooleanProperty serverOnline = new SimpleBooleanProperty(false);

    public static BooleanProperty serverOnlineProperty() {
        return serverOnline;
    }

    public static void setServerOnline(boolean value) {
        serverOnline.set(value);
    }

    public static boolean isServerOnline() {
        return serverOnline.get();
    }


    public User getLoggedUser() {
        return loggedUser;
    }

    public void setLoggedUser(User user) {
        this.loggedUser = user;
    }

    public Mail getCurrentMail() {
        return currentMail;
    }

    public void setCurrentMail(Mail mail) {
        this.currentMail = mail;
    }

    public boolean isReply() {
        return reply;
    }

    public void setReply(boolean reply) {
        this.reply = reply;
    }

    public boolean isReplyAll() {
        return replyAll;
    }

    public void setReplyAll(boolean replyAll) {
        this.replyAll = replyAll;
    }

    public boolean isForward() {
        return forward;
    }

    public void setForward(boolean forward) {
        this.forward = forward;
    }

    public static int getAssignedPort() {
        return assignedPort;
    }

    public static void setAssignedPort(int newAssignedPort) {
        assignedPort = newAssignedPort;
    }
}
