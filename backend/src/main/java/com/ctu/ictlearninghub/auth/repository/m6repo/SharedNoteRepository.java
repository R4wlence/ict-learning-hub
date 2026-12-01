package com.ctu.ictlearninghub.auth.repository.m6repo;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SharedNoteRepository extends JpaRepository<SharedNote, Long> {
    List<SharedNote> findByHiddenFalseAndSubjectYearLevelInOrderByCreatedAtDesc(
            List<YearLevel> levels);
    List<SharedNote> findByHiddenFalseAndSubjectIdAndSubjectYearLevelInOrderByCreatedAtDesc(
            long subjectId, List<YearLevel> levels);
    List<SharedNote> findAllByOrderByCreatedAtDesc();
}
