package com.github.memento_mori.web_chat.controller;

import com.github.memento_mori.web_chat.Message;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/public")
    @SendTo("/topic/public")
    public String sendPublicMessage(String message) {
        System.out.println("Received public message: " + message);
        return message;
    }

    @MessageMapping("/private")
    public void sendPrivateMessage(Message message) {
        System.out.println("Received private message to " + message.getTo() + ": " + message.getContent());
        messagingTemplate.convertAndSendToUser(message.getTo(), "/queue/private", message.getContent());
    }
}