package com.example.telegrambot.command;

public interface CommandHandler {
    default String handle(String userName) {
        return handle(userName, "");
    }
    
    String handle(String userName, String args);
}
