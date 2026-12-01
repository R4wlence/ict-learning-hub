package com.ctu.ictlearninghub.auth.repository.m7repo;

import com.ctu.ictlearninghub.auth.entity.m7entity.Notification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(long recipientId);
    long countByRecipientIdAndReadFalse(long recipientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Notification> findByIdAndRecipientId(long id, long recipientId);

    @Modifying
    @Query("""
            update Notification n
            set n.read = true
            where n.recipient.id = :recipientId and n.read = false
            """)
    int markAllAsReadByRecipientId(@Param("recipientId") long recipientId);
}
