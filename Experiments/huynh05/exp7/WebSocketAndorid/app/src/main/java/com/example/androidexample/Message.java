package com.example.androidexample;

/**
 * Model class for sent and received messages
 */
public class Message {
    String message; // the message that this object holds
    boolean sentByOwner; // true if client sent this message, false otherwise.

    public Message(String message, boolean sentByOwner) {
        this.message = message;
        this.sentByOwner = sentByOwner;
    }

    public String getMessage() {return message;}

    public boolean sentByOwner() {return sentByOwner;}
}
