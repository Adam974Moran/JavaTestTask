package com.github.memento_mori.web_chat.repository;

import com.github.memento_mori.web_chat.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderIdAndReceiverIdAndStatusOrSenderIdAndReceiverIdAndStatusOrSenderIdAndReceiverIdAndStatusOrSenderIdAndReceiverIdAndStatusOrderBySentAtAsc(Long senderId, Long receiverId, String status, Long senderId2, Long receiverId2, String status2, Long senderId3, Long receiverId3, String status3, Long senderId4, Long receiverId4, String status4);
    List<Message> findByReceiverIdAndStatusOrderBySentAtAsc(Long receiverId, String status);
    List<Message> findBySenderIdAndReceiverIdAndStatusOrderBySentAtAsc(Long senderId, Long receiverId, String status);
    List<Message> findAllBySenderIdOrReceiverIdAfterOrderBySentAtDesc(Long senderId, Long senderId1);
}
