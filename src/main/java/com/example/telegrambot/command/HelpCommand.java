package com.example.telegrambot.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@BotCommand(name = "/help", description = "показать список команд")
public class HelpCommand implements CommandHandler {

    @Autowired
    private CommandRegistry commandRegistry;

    @Override
    public String handle(String userName, String args) {
        return commandRegistry.getHelpMessage();
    }
}
