package com.example.telegrambot.command;

import org.springframework.stereotype.Component;

@Component
@BotCommand(name = "/info", description = "информация о боте")
public class InfoCommand implements CommandHandler {
    @Override
    public String handle(String userName, String args) {
        return """
                🤖 Информация о боте:
                
                Имя: Spring Boot Bot
                Версия: 1.0.0
                Технологии: Java 17, Spring Boot, TelegramBots
                """;
    }
}
