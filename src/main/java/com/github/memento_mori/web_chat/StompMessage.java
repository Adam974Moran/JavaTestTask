package com.github.memento_mori.web_chat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Setter
@Getter
@AllArgsConstructor
public class StompMessage {
    private String sender;
    private String receiver;
    private String content;
    private OffsetDateTime sentAt;
}
