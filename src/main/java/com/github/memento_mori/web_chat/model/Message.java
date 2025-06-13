package com.github.memento_mori.web_chat.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    public static final String STATUS_0 = "WAITING";
    public static final String STATUS_1 = "SENT";
    public static final String STATUS_2 = "READ";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, name = "sender_id")
    private Long senderId;
    @Column(nullable = false, name = "receiver_id")
    private Long receiverId;
    @Column(nullable = false, name = "message")
    private String message;
    @Column(nullable = false, name = "status")
    private String status;
    @Column(nullable = false, name = "sent_at")
    private OffsetDateTime sentAt;

    public Message(Long senderId, Long receiverId, String message, String status, OffsetDateTime sentAt) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.status = status;
        this.sentAt = sentAt;
    }
}
