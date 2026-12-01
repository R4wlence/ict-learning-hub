package com.ctu.ictlearninghub.auth.repository.m7repo;

import com.ctu.ictlearninghub.auth.entity.m7entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRecipientIdOrderBySentAtDesc(long recipientId);
    List<Message> findBySenderIdAndRecipientIdOrderBySentAtAsc(long senderId, long recipientId);
    long countByRecipientIdAndReadFalse(long recipientId);
    Optional<Message> findByIdAndRecipientId(long id, long recipientId);
}
