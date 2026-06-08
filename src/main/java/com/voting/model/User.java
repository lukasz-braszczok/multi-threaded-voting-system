package com.voting.model;

import java.io.Serializable;

/**
 * Data Transfer Object (DTO) representing a system user entity.
 * Holds immutable data during individual network sessions.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String login;
    private boolean isAdmin;

    /**
     * Constructs a validated user instance retrieved from the persistence layer.
     *
     * @param id The unique relational primary key identity from the database.
     * @param login The unique username credential of the client.
     * @param isAdmin Authorization flag checking if the user possesses administrative privileges.
     */
    public User(int id, String login, boolean isAdmin) {
        this.id = id;
        this.login = login;
        this.isAdmin = isAdmin;
    }

    /**
     * Gets the unique database primary key of the user.
     * @return Relational identifier.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the public username profile string.
     * @return User's unique handle.
     */
    public String getLogin() {
        return login;
    }

    /**
     * Security authorization check verifying role scope.
     * @return true if account has administrative clearance, false for standard participants.
     */
    public boolean isAdmin() {
        return isAdmin;
    }
}