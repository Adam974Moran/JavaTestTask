package com.github.memento_mori.web_chat.controller;

import com.github.memento_mori.web_chat.StompMessage;
import com.github.memento_mori.web_chat.service.MessageService;
import lombok.AllArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@AllArgsConstructor
public class ChatController {

    private final MessageService messageService;

    @MessageMapping("/private")
    public void sendPrivateMessage(StompMessage message) {

        System.out.println("We got this in ChatController");
        try {
            System.out.println("Получено сообщение: " + message);
            messageService.sendPrivateMessage(message);
        } catch (Exception e) {
            System.err.println("Ошибка при доставке сообщений для " + message.getReceiver() + ": " + e.getMessage());
        }
    }
}