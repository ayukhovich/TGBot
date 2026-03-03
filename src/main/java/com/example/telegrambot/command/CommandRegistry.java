package com.example.telegrambot.command;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@Slf4j
@Component
public class CommandRegistry {

    private final Map<String, CommandHandler> commandHandlers = new LinkedHashMap<>();
    private final Map<String, String> commandDescriptions = new LinkedHashMap<>();

    public CommandRegistry(List<CommandHandler> handlers) {
        for (CommandHandler handler : handlers) {
            BotCommand annotation = handler.getClass().getAnnotation(BotCommand.class);
            if (annotation != null) {
                register(annotation.name(), handler, annotation.description());
            }
        }
    }

    public void register(String command, CommandHandler handler) {
        register(command, handler, "");
    }

    public void register(String command, CommandHandler handler, String description) {
        commandHandlers.put(command.toLowerCase(), handler);
        commandDescriptions.put(command.toLowerCase(), description);
        log.info("Registered command: {}", command);
    }

    public void register(String command, BiFunction<String, String, String> handler) {
        register(command, handler, "");
    }

    public void register(String command, BiFunction<String, String, String> handler, String description) {
        CommandHandler wrapper = (userName, args) -> handler.apply(userName, args);
        register(command, wrapper, description);
    }

    public String processCommand(String command, String userName) {
        String lowerCommand = command.toLowerCase();
        
        CommandHandler handler = commandHandlers.get(lowerCommand);
        if (handler != null) {
            String args = "";
            if (lowerCommand.contains(" ")) {
                args = command.substring(command.indexOf(" ") + 1);
            }
            return handler.handle(userName, args);
        }

        return "Неизвестная команда. Введите /help для списка команд.";
    }

    public List<String> getRegisteredCommands() {
        return new ArrayList<>(commandHandlers.keySet());
    }

    public String getHelpMessage() {
        StringBuilder sb = new StringBuilder("📋 Доступные команды:\n\n");
        for (Map.Entry<String, String> entry : commandDescriptions.entrySet()) {
            String desc = entry.getValue();
            if (!desc.isEmpty()) {
                sb.append(entry.getKey()).append(" - ").append(desc).append("\n");
            }
        }
        return sb.toString();
    }
}
