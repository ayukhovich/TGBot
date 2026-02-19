package com.example.telegrambot.config;

import com.example.telegrambot.bot.MyTelegramBot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Slf4j
@Configuration
public class TelegramBotConfig {

    @Bean
    public TelegramBotsApi telegramBotsApi(MyTelegramBot myTelegramBot) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(myTelegramBot);
            log.info("Telegram бот успешно зарегистрирован!");
            return botsApi;
        } catch (TelegramApiException e) {
            log.error("Ошибка регистрации Telegram бота: {}", e.getMessage());
            throw new RuntimeException("Ошибка регистрации бота", e);
        }
    }
}