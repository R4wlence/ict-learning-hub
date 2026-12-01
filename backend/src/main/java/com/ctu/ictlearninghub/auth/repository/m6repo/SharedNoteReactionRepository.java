package com.ctu.ictlearninghub.auth.repository.m6repo;

import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteReaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SharedNoteReactionRepository extends JpaRepository<SharedNoteReaction, Long> {
    Optional<SharedNoteReaction> findBySharedNoteIdAndUserId(long sharedNoteId, long userId);
    long countBySharedNoteIdAndType(long sharedNoteId, ReactionType type);
    void deleteBySharedNoteId(long sharedNoteId);
}
