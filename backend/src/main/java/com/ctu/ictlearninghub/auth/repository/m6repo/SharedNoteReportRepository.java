package com.ctu.ictlearninghub.auth.repository.m6repo;

import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SharedNoteReportRepository extends JpaRepository<SharedNoteReport, Long> {
    List<SharedNoteReport> findByStatusOrderByCreatedAtDesc(ReportStatus status);
    List<SharedNoteReport> findAllByOrderByCreatedAtDesc();
    boolean existsBySharedNoteIdAndReporterIdAndStatus(
            long sharedNoteId, long reporterId, ReportStatus status);
    void deleteBySharedNoteId(long sharedNoteId);
}
