package com.example.telegrambot.command;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

@Component
public class CommandHandlerBeanPostProcessor implements BeanPostProcessor {

    @Autowired
    private CommandRegistry commandRegistry;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof CommandHandler handler) {
            BotCommand annotation = bean.getClass().getAnnotation(BotCommand.class);
            if (annotation != null) {
                commandRegistry.register(annotation.name(), handler, annotation.description());
            }
        }
        return bean;
    }
}
