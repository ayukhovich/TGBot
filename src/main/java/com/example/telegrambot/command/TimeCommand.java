package com.example.telegrambot.command;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@BotCommand(name = "/time", description = "текущее время")
public class TimeCommand implements CommandHandler {
    @Override
    public String handle(String userName, String args) {
        return "🕐 Текущее время: " + 
               LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }
}
