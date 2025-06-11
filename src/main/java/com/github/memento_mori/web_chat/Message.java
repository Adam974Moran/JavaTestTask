package com.github.memento_mori.web_chat;

public class Message {
    private String to; // Получатель (для приватных сообщений)
    private String content; // Содержимое сообщения

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
