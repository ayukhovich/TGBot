package com.example.telegrambot.command;

import org.springframework.stereotype.Component;

@Component
@BotCommand(name = "/echo", description = "повторить ваш текст")
public class EchoCommand implements CommandHandler {
    @Override
    public String handle(String userName, String args) {
        return "📢 Эхо: " + args;
    }
}
