package com.example.telegrambot.command;

import org.springframework.stereotype.Component;

@Component
@BotCommand(name = "/start", description = "начать работу")
public class StartCommand implements CommandHandler {
    @Override
    public String handle(String userName, String args) {
        return String.format("""
                Привет, @%s! 👋
                
                Я Telegram бот на Spring Boot.
                Используй /help чтобы увидеть все команды.
                """, userName);
    }
}
