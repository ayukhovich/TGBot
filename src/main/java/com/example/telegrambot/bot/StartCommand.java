package com.example.telegrambot.bot;

import com.kaleert.nyagram.command.BotCommand;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.command.CommandHandler;

// 1. Объявляем класс как команду
@BotCommand(value = "/start", description = "Приветствие")
public class StartCommand {

    // 2. Указываем метод-обработчик
    @CommandHandler
    public void execute(CommandContext ctx) {
        // 3. Отправляем ответ
        ctx.reply("Привет! Я живой! 😺\nЯ работаю на <b>Nyagram</b>.");
    }
}