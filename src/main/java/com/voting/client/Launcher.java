package com.voting.client;

/**
 * Fallback auxiliary entrypoint wrapper class required to properly execute JavaFX modules.
 * Prevents runtime classpath verification crashes inside typical modular development spaces.
 */
public class Launcher {

    /**
     * Proxies startup lifecycle procedures.
     * @param args Standard environment variables.
     */
    public static void main(String[] args) {
        VotingClientFX.main(args);
    }
}