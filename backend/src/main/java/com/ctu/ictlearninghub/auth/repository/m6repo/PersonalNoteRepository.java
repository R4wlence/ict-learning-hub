package com.ctu.ictlearninghub.auth.repository.m6repo;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m6entity.PersonalNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonalNoteRepository extends JpaRepository<PersonalNote, Long> {
    List<PersonalNote> findByUserIdOrderByUpdatedAtDesc(long userId);
    List<PersonalNote> findByUserIdAndSubjectIdOrderByUpdatedAtDesc(long userId, long subjectId);
    List<PersonalNote> findByUserIdAndSubjectYearLevelOrderByUpdatedAtDesc(
            long userId, YearLevel yearLevel);
}
