package com.example.telegrambot.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserActivityService {

    private final Map<Long, UserActivity> userActivities = new ConcurrentHashMap<>();
    private final Map<Long, Long> lastBotMessages = new ConcurrentHashMap<>();

    public void recordUserActivity(long chatId, Update update) {
        userActivities.put(chatId, new UserActivity(System.currentTimeMillis(), update.getMessage().getMessageId()));
    }

    public void recordBotMessage(long chatId, long messageId) {
        lastBotMessages.put(chatId, messageId);
    }

    @Scheduled(fixedRate = 10000)
    public void cleanupInactiveUsers() {
        long now = System.currentTimeMillis();
        long inactiveThreshold = 60_000;

        userActivities.entrySet().removeIf(entry -> {
            long chatId = entry.getKey();
            long lastActivity = entry.getValue().lastActivityTime;

            if (now - lastActivity > inactiveThreshold) {
                cleanupChat(chatId);
                return true;
            }
            return false;
        });
    }

    private void cleanupChat(long chatId) {
        userActivities.remove(chatId);
        lastBotMessages.remove(chatId);
    }

    public long getLastActivityTime(long chatId) {
        UserActivity activity = userActivities.get(chatId);
        return activity != null ? activity.lastActivityTime : 0;
    }

    private static class UserActivity {
        final long lastActivityTime;
        final int lastMessageId;

        UserActivity(long lastActivityTime, int lastMessageId) {
            this.lastActivityTime = lastActivityTime;
            this.lastMessageId = lastMessageId;
        }
    }
}
