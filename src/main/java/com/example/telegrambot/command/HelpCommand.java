package com.example.telegrambot.command;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
@BotCommand(name = "/help", description = "показать список команд")
public class HelpCommand implements CommandHandler {

    private final CommandRegistry commandRegistry;

    public HelpCommand(ObjectProvider<CommandRegistry> commandRegistryProvider) {
        this.commandRegistry = commandRegistryProvider.getObject();
    }

    @Override
    public String handle(String userName, String args) {
        return commandRegistry.getHelpMessage();
    }
}
