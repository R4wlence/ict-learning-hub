package com.ctu.ictlearninghub.auth.repository.m4repo;

import com.ctu.ictlearninghub.auth.entity.m4entity.Quiz;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findBySubject_IdAndPublishedTrueOrderByIdAsc(long subjectId);
    List<Quiz> findByLearningMaterial_IdAndPublishedTrueOrderByIdAsc(long materialId);
    List<Quiz> findBySubject_IdOrderByIdAsc(long subjectId);

    @Query("""
            select q from Quiz q
            where q.published = true
              and q.subject.yearLevel in :levels
              and (lower(q.title) like lower(concat('%', :query, '%'))
                   or lower(coalesce(q.description, '')) like lower(concat('%', :query, '%')))
            order by q.subject.yearLevel asc, q.title asc
            """)
    List<Quiz> searchAccessible(
            @Param("query") String query,
            @Param("levels") List<YearLevel> levels,
            Pageable pageable);
}
