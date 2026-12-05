package com.example.soap.security;

import java.io.IOException;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import org.apache.wss4j.common.ext.WSPasswordCallback;

/** Fournit à WSS4J le secret associé à un utilisateur connu. */
public class PasswordCallback implements CallbackHandler {
    private final String username;
    private final String password;

    public PasswordCallback(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public void handle(Callback[] callbacks)
            throws IOException, UnsupportedCallbackException {
        for (Callback callback : callbacks) {
            if (!(callback instanceof WSPasswordCallback pc)) {
                throw new UnsupportedCallbackException(callback);
            }
            if (!username.equals(pc.getIdentifier())) {
                throw new IOException("Utilisateur inconnu");
            }
            pc.setPassword(password);
        }
    }

    public static String username() {
        return System.getenv().getOrDefault("SOAP_USERNAME", "student");
    }

    public static String password() {
        return System.getenv().getOrDefault("SOAP_PASSWORD", "soap123");
    }
}
