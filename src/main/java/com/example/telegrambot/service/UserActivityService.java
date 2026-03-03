package com.example.telegrambot.service;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class UserActivityService {

    private final Map<Long, UserActivity> userActivities = new ConcurrentHashMap<>();
    private final Map<Long, List<Integer>> userMessages = new ConcurrentHashMap<>();

    @Setter
    private TelegramLongPollingBot bot;

    @Value("${telegram.cleanup.enabled:true}")
    private boolean cleanupEnabled;

    @Value("${telegram.cleanup.interval-ms:10000}")
    private long cleanupIntervalMs;

    @Value("${telegram.cleanup.inactive-timeout-ms:60000}")
    private long inactiveTimeoutMs;

    public void recordUserActivity(long chatId, Update update) {
        userActivities.put(chatId, new UserActivity(System.currentTimeMillis()));
        userMessages.computeIfAbsent(chatId, k -> new ArrayList<>()).add(update.getMessage().getMessageId());
    }

    public void recordBotMessage(long chatId, int messageId) {
        userMessages.computeIfAbsent(chatId, k -> new ArrayList<>()).add(messageId);
    }

    @Scheduled(fixedRateString = "${telegram.cleanup.interval-ms:10000}")
    public void cleanupInactiveUsers() {
        if (!cleanupEnabled) return;

        long now = System.currentTimeMillis();

        List<Long> toRemove = new ArrayList<>();

        for (Map.Entry<Long, UserActivity> entry : userActivities.entrySet()) {
            long chatId = entry.getKey();
            long lastActivity = entry.getValue().lastActivityTime;

            if (now - lastActivity > inactiveTimeoutMs) {
                deleteMessages(chatId);
                toRemove.add(chatId);
            }
        }

        for (Long chatId : toRemove) {
            cleanupChat(chatId);
        }
    }

    private void deleteMessages(long chatId) {
        List<Integer> messages = userMessages.get(chatId);
        if (messages == null || bot == null) return;

        for (int messageId : messages) {
            try {
                DeleteMessage deleteMessage = new DeleteMessage();
                deleteMessage.setChatId(chatId);
                deleteMessage.setMessageId(messageId);
                bot.execute(deleteMessage);
            } catch (TelegramApiException e) {
                log.error("Failed to delete message {} in chat {}: {}", messageId, chatId, e.getMessage());
            }
        }
    }

    private void cleanupChat(long chatId) {
        userActivities.remove(chatId);
        userMessages.remove(chatId);
    }

    private static class UserActivity {
        final long lastActivityTime;

        UserActivity(long lastActivityTime) {
            this.lastActivityTime = lastActivityTime;
        }
    }
}
