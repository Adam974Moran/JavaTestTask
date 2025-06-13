package com.github.memento_mori.web_chat.service;

import com.github.memento_mori.web_chat.StompMessage;
import com.github.memento_mori.web_chat.model.Message;
import com.github.memento_mori.web_chat.model.User;
import com.github.memento_mori.web_chat.repository.MessageRepository;
import com.github.memento_mori.web_chat.repository.UserRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AllArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class MessageService {

    private SimpMessagingTemplate messagingTemplate;
    private SimpUserRegistry userRegistry;
    private MessageRepository messageRepository;
    private UserRepository userRepository;
    private UserService userService;

    public void sendPrivateMessage(StompMessage stompMessage) {
        Message messageToSend = new Message(
                (userRepository.findByUsername(stompMessage.getSender()).orElseThrow(() ->
                        new IllegalArgumentException("User not found"))).getId(),
                (userRepository.findByUsername(stompMessage.getReceiver()).orElseThrow(() ->
                        new IllegalArgumentException("User not found"))).getId(),
                stompMessage.getContent(),
                Message.STATUS_0,
                OffsetDateTime.now()
        );
        if(isUserOnline(stompMessage.getReceiver())) {
            messageToSend.setStatus(Message.STATUS_1);
            stompMessage.setSentAt(messageToSend.getSentAt());
            messagingTemplate.convertAndSendToUser(stompMessage.getReceiver(), "/queue/private", stompMessage);
        }
        messageRepository.save(messageToSend);
        System.out.println("We got this in MessageService");
    }



//    public String dateToString(OffsetDateTime dateTime) {
//        return dateTime.getDayOfMonth() + " " +
//                dateTime.getMonth().toString() + " " +
//                dateTime.getYear() + " " +
//                dateTime.getHour() + ":" +
//                dateTime.getMinute();
//    }

    public boolean isUserOnline(String username) {
        return userRegistry.getUser(username) != null;
    }

    public List<StompMessage> getExistingStompMessages(String firstUsername, String lastUsername) {
        List<Message> messages = getExistingMessages(firstUsername, lastUsername);
        List<StompMessage> stompMessages = new ArrayList<>();
        for (Message message : messages) {
            stompMessages.add(new StompMessage(
                    userRepository.findById(message.getSenderId()).orElseThrow(() ->
                            new IllegalArgumentException("Получатель с id " + message.getSenderId() + " не найден")
                    ).getUsername(),
                    userRepository.findById(message.getReceiverId()).orElseThrow(() ->
                            new IllegalArgumentException("Получатель с id " + message.getReceiverId() + " не найден")
                    ).getUsername(),
                    message.getMessage(),
                    message.getSentAt()
            ));
        }
        return stompMessages;
    }

    public List<Message> getExistingMessages(String firstUsername, String lastUsername) {
        Long firstUserId = (userRepository.findByUsername(firstUsername).orElseThrow(() ->
                        new IllegalArgumentException("Получатель " + firstUsername + " не найден")
        )).getId();
        Long lastUserId = (userRepository.findByUsername(lastUsername).orElseThrow(() ->
                new IllegalArgumentException("Получатель " + lastUsername + " не найден")
        )).getId();
        return messageRepository.findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderBySentAtAsc(
                firstUserId, lastUserId,
                lastUserId, firstUserId
        );
    }

    public Map<String, Integer> getNumberOfUnreadMessages(String receiver) {
        Map<String, Integer> userNumbers = new HashMap<>();
        User currentUser = userRepository.findByUsername(receiver).orElseThrow(() ->
                new IllegalArgumentException("Пользователь с именем " + receiver + " не найден!"));
        List<Message> messages = messageRepository.findAllBySenderIdAndStatusAndStatusOrReceiverIdAndStatusAndStatus(
                currentUser.getId(),
                Message.STATUS_0, Message.STATUS_1,
                currentUser.getId(),
                Message.STATUS_0, Message.STATUS_1
        );
        List<User> users = userService.getOtherUsers(receiver);
        for (User user : users) {
            Integer numberOfUnreadMessages = 0;
            for(Message message : messages) {
                if(message.getSenderId().equals(user.getId())) {
                    numberOfUnreadMessages++;
                }
            }
            userNumbers.put(user.getUsername(), numberOfUnreadMessages);
        }
        return userNumbers;
    }

    public List<String> getCurrentUserChats(String username) {
        Long userId = (userRepository.findByUsername(username).orElseThrow(() ->
                new IllegalArgumentException("Получатель " + username + " не найден")
        )).getId();
        List<Message> messageList = messageRepository.findAllBySenderIdOrReceiverIdAfterOrderBySentAtDesc(userId, userId);
        Set<Long> userIds = new HashSet<>();
        for(Message message : messageList) {
            if(message.getSenderId().equals(userId)) {
                userIds.add(message.getReceiverId());
            }
            else {
                userIds.add(message.getSenderId());
            }
        }
        Set<String> chats = new HashSet<>();
        for(Long chatId : userIds) {
            chats.add(userRepository.findById(chatId).orElseThrow(() ->
                    new IllegalArgumentException("Пользователь с id " + chatId + " не существует!")).getUsername());
        }
        return chats.stream().toList();
    }

    @Transactional
    public void sendWaitingMessages(String receiver, String sender) {
        Long userId = (userRepository.findByUsername(receiver).orElseThrow(() ->
                new IllegalArgumentException("Получатель " + receiver + " не найден"))).getId();
        List<Message> waitingMessages = messageRepository.findByReceiverIdAndStatusOrderBySentAtAsc(userId, Message.STATUS_0);
        for(Message message : waitingMessages) {
            StompMessage stompMessage = new StompMessage(
                    (userRepository.findById(message.getSenderId()).orElseThrow(() ->
                            new IllegalArgumentException("Отправитель " + receiver + " не найден")
                    )).getUsername(),
                    (userRepository.findById(message.getReceiverId()).orElseThrow(() ->
                            new IllegalArgumentException("Получатель " + receiver + " не найден")
                    )).getUsername(),
                    message.getMessage(),
                    message.getSentAt()
            );
            if(!isUserOnline(receiver)) {
                break;
            }
            messagingTemplate.convertAndSendToUser(receiver, "/queue/private", stompMessage);
            message.setStatus(Message.STATUS_1);
            messageRepository.save(message);
            System.out.println("Доставлено сообщение для " + receiver + ": " + message.getMessage());
        }
    }

    @Transactional
    public void markMessagesAsRead(String receiver, String sender) {
        Long receiverId = (userRepository.findByUsername(receiver).orElseThrow(() ->
                new IllegalArgumentException("Получатель " + receiver + " не найден"))).getId();
        Long senderId = (userRepository.findByUsername(sender).orElseThrow(() ->
                new IllegalArgumentException("Отправитель " + sender + " не найден"))).getId();
        List<Message> sentMessages = (messageRepository.findBySenderIdAndReceiverIdAndStatusOrderBySentAtAsc(senderId, receiverId, Message.STATUS_1));
    }
}
