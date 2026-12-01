package com.ctu.ictlearninghub.auth.repository.m2repo;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    public List<Subject> findByYearLevelInOrderByYearLevelAscCodeAsc(List<YearLevel> levels);
    public boolean existsByCodeIgnoreCase(String code);

    long countByYearLevelIn(List<YearLevel> levels);

    @Query("""
            select s from Subject s
            where s.yearLevel in :levels
              and (lower(s.title) like lower(concat('%', :query, '%'))
                   or lower(s.code) like lower(concat('%', :query, '%'))
                   or lower(coalesce(s.description, '')) like lower(concat('%', :query, '%')))
            order by s.yearLevel asc, s.code asc
            """)
    List<Subject> searchAccessible(
            @Param("query") String query,
            @Param("levels") List<YearLevel> levels,
            Pageable pageable);
    List<Subject> findByYearLevelInAndTitleContainingIgnoreCase(List<YearLevel> unlockedLevels, String keyword);
}
