package com.ctu.ictlearninghub.auth.repository.m2repo;

import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {
    List<LearningMaterial> findBySubjectIdAndApprovedTrueOrderByOrderIndexAsc(Long subjectId);
    List<LearningMaterial> findByApprovedFalseOrderByCreatedAtAsc();
    List<LearningMaterial> findByCreatedBy_IdOrderByCreatedAtDesc(Long userId);
    Optional<LearningMaterial> findByIdAndApprovedTrue(Long id);
    long countBySubject_IdAndApprovedTrue(Long subjectId);
    long countBySubject_YearLevelInAndApprovedTrue(List<YearLevel> yearLevels);
    void deleteAllBySubject(Subject subject);

    @Query("""
            select m from LearningMaterial m
            where m.approved = true
              and m.subject.yearLevel in :levels
              and (lower(coalesce(m.title, '')) like lower(concat('%', :query, '%'))
                   or lower(coalesce(m.contentBody, '')) like lower(concat('%', :query, '%')))
            order by m.subject.yearLevel asc, m.subject.code asc, m.orderIndex asc
            """)
    List<LearningMaterial> searchAccessible(
            @Param("query") String query,
            @Param("levels") List<YearLevel> levels,
            Pageable pageable);
}
