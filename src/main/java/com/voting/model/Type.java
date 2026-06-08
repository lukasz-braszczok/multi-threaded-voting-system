package com.voting.model;

import java.io.Serializable;

/**
 * Enumeration representing the types of network messages exchanged
 * between the client and the server within the voting system protocol.
 */
public enum Type implements Serializable {
    /** Request to authenticate a user. */
    LOGIN,
    /** Response sent when authentication is successful. */
    LOGIN_SUCCESS,
    /** Response sent when authentication fails. */
    LOGIN_ERROR,

    /** Request to register a new user account. */
    REGISTER,
    /** Response sent when registration is successful. */
    REGISTER_SUCCESS,
    /** Response sent when registration fails. */
    REGISTER_ERROR,

    /** Request to fetch all available polls from the database. */
    GET_POLLS,
    /** Response containing the list of available polls. */
    SEND_POLLS,

    /** Request to submit a single vote for a specific poll option. */
    VOTE,
    /** Response sent when a vote is successfully cast and committed. */
    VOTE_SUCCESS,
    /** Response sent when a vote is rejected (e.g., double voting protection). */
    VOTE_ERROR,

    /** Request to fetch the aggregated statistical results of a specific poll. */
    GET_RESULTS,
    /** Response containing the map of options and their respective vote counts. */
    SEND_RESULTS,

    /** Administrative request to append a new poll with its options. */
    ADD_POLL,
    /** Administrative request to completely purge a poll by its ID. */
    DELETE_POLL,

    /** Administrative request to update the main question string of a poll. */
    EDIT_POLL,
    /** Administrative request to modify the text label of an existing poll option. */
    EDIT_OPTION,

    /** Standard response for successfully executed administrative command. */
    ADMIN_SUCCESS,
    /** Standard response when an administrative command fails due to a database constraint. */
    ADMIN_ERROR
}