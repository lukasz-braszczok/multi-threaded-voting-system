package com.voting.model;

import java.io.Serializable;

/**
 * Unified application protocol wrapper encapsulating network transfer data.
 * Utilizes native Java Object Serialization to safely transport data objects.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private Type type;
    private Object data;

    /**
     * Constructs a new network message envelope.
     *
     * @param type The operational command or status type of the message.
     * @param data The payload associated with the message (e.g., User object, lists, maps, arrays).
     */
    public Message(Type type, Object data) {
        this.type = type;
        this.data = data;
    }

    /**
     * Retrieves the specific network protocol command type.
     * @return The message type.
     */
    public Type getType() {
        return type;
    }

    /**
     * Retrieves the raw object payload carried by this message envelope.
     * @return The generic data object, requiring casting based on the associated Type.
     */
    public Object getData() {
        return data;
    }
}