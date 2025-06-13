package com.github.memento_mori.web_chat.repository;

import com.github.memento_mori.web_chat.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderBySentAtAsc(Long senderId, Long receiverId, Long senderId2, Long receiverId2);
    List<Message> findByReceiverIdAndStatusOrderBySentAtAsc(Long receiverId, String status);
    List<Message> findBySenderIdAndReceiverIdAndStatusOrderBySentAtAsc(Long senderId, Long receiverId, String status);
    List<Message> findAllBySenderIdOrReceiverIdAfterOrderBySentAtDesc(Long senderId, Long senderId1);
    List<Message> findAllBySenderIdAndStatusAndStatusOrReceiverIdAndStatusAndStatus(Long senderId, String status, String status2, Long receiverId, String status3, String status4);
}
