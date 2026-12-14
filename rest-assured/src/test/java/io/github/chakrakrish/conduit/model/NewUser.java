package io.github.chakrakrish.conduit.model;

import java.util.UUID;

/** Request body for registration, serialised by Jackson as {"user": {...}}. */
public record NewUser(String username, String email, String password) {

    public static NewUser unique(String password) {
        String id = UUID.randomUUID().toString().substring(0, 10);
        return new NewUser("ra_" + id, "ra_" + id + "@example.com", password);
    }

    public NewUser withEmail(String otherEmail) {
        return new NewUser(username + "_dup", otherEmail, password);
    }
}
