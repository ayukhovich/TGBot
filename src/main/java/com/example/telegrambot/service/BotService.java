package com.example.telegrambot.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class BotService {
    
    public String processCommand(String command, String userName) {
        switch (command.toLowerCase()) {
            case "/start":
                return getStartMessage(userName);
            case "/help":
                return getHelpMessage();
            case "/info":
                return getInfoMessage();
            case "/time":
                return getCurrentTime();
            default:
                return "Неизвестная команда. Введите /help для списка команд.";
        }
    }

    private String getStartMessage(String userName) {
        return String.format("""
                Привет, @%s! 👋
                
                Я Telegram бот на Spring Boot.
                Используй /help чтобы увидеть все команды.
                """, userName);
    }

    private String getHelpMessage() {
        return """
                📋 Доступные команды:
                
                /start - начать работу
                /help - показать это сообщение
                /info - информация о боте
                /time - текущее время
                /echo <текст> - повторить ваш текст
                """;
    }

    private String getInfoMessage() {
        return """
                🤖 Информация о боте:
                
                Имя: Spring Boot Bot
                Версия: 1.0.0
                Технологии: Java 17, Spring Boot, TelegramBots
                """;
    }

    private String getCurrentTime() {
        return "🕐 Текущее время: " + 
               LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }

    public String echo(String text) {
        return "📢 Эхо: " + text;
    }
}