package com.ctu.ictlearninghub.auth.repository.m5repo;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m5entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    @Query("""
            select a from Announcement a
            where a.active = true
              and (a.targetYearLevel is null or a.targetYearLevel in :yearLevels)
            order by a.pinned desc, a.createdAt desc
            """)
    List<Announcement> findVisibleForStudent(@Param("yearLevels") List<YearLevel> yearLevels);

    @Query("""
            select a from Announcement a
            where a.active = true
              and (a.targetYearLevel is null or a.targetYearLevel in :yearLevels)
            order by a.pinned desc, a.createdAt desc
            """)
    List<Announcement> findTop5VisibleForStudent(
            @Param("yearLevels") List<YearLevel> yearLevels,
            org.springframework.data.domain.Pageable pageable);

    List<Announcement> findAllByOrderByPinnedDescCreatedAtDesc();
}
