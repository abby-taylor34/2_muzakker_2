package com.example.androidexample;

public class Message {
    String message;
    boolean sentByOwner;

    public Message(String message, boolean sentByOwner) {
        this.message = message;
        this.sentByOwner = sentByOwner;
    }

    public String getMessage() {return message;}

    public boolean sentByOwner() {return sentByOwner;}
}
