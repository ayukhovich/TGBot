package com.example.telegrambot.bot;

import com.example.telegrambot.command.CommandRegistry;
import com.example.telegrambot.service.UserActivityService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
@Component
public class MyTelegramBot extends TelegramLongPollingBot {

    private final CommandRegistry commandRegistry;
    private final UserActivityService userActivityService;

    @Value("${telegram.bot.username}")
    private String botUsername;

    public MyTelegramBot(CommandRegistry commandRegistry,
                          UserActivityService userActivityService,
                          @Value("${telegram.bot.token}") String botToken) {
        super(botToken);
        this.commandRegistry = commandRegistry;
        this.userActivityService = userActivityService;
        this.userActivityService.setBot(this);
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getUserName();

            log.info("Получено сообщение от @{}: {}", userName, messageText);

            String responseText = commandRegistry.processCommand(messageText, userName);
            
            userActivityService.recordUserActivity(chatId, update);
            sendMessage(chatId, responseText);
        }
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        String escapedText = StringEscapeUtils.escapeHtml4(text);
        message.setText(escapedText);
        message.setParseMode("HTML");

        try {
            Message sentMessage = execute(message);
            userActivityService.recordBotMessage(chatId, sentMessage.getMessageId());
            log.info("Ответ отправлен в чат {}", chatId);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки сообщения: {}", e.getMessage());
        }
    }
}