package com.ctu.ictlearninghub.auth.repository.m6repo;

import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SharedNoteCommentRepository extends JpaRepository<SharedNoteComment, Long> {
    List<SharedNoteComment> findBySharedNoteIdOrderByCreatedAtAsc(long sharedNoteId);
    long countBySharedNoteId(long sharedNoteId);
    void deleteBySharedNoteId(long sharedNoteId);
}
