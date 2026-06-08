package com.voting.model;

import java.io.Serializable;
import java.util.List;

/**
 * Domain model entity structuring a single survey/poll question
 * alongside its dynamic multiple-choice collection strings.
 */
public class Poll implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String question;
    private List<String> options;

    /**
     * Instantiates a fully populated composite poll item.
     *
     * @param id The primary identifier assigned by the persistence layer.
     * @param question The main query topic text.
     * @param options The localized string answers mapping to this question block.
     */
    public Poll(int id, String question, List<String> options) {
        this.id = id;
        this.question = question;
        this.options = options;
    }

    /**
     * Gets the poll object identification index.
     * @return Unique ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the headline question statement.
     * @return Core question string.
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Gets the collection of multiple-choice textual choices.
     * @return Unmodifiable or reference list containing answers options.
     */
    public List<String> getOptions() {
        return options;
    }

    /**
     * Provides formatted visualization for UI representation.
     */
    @Override
    public String toString() {
        return "ID: " + id + " | Question: " + question;
    }
}