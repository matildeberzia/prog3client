package org.example.mail_client;

import org.example.mail_client.model.UserSession;

public interface Session {
    public void init();
    public void setSession(UserSession session);
}
