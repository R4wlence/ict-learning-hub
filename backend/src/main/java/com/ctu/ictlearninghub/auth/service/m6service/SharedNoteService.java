package com.ctu.ictlearninghub.auth.service.m6service;

import com.ctu.ictlearninghub.auth.dto.m6dto.CommentRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.CommentResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ModerationRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReactionSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteResponse;
import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;
import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

import java.util.List;

public interface SharedNoteService {
    SharedNoteResponse publishSharedNote(SharedNoteRequest request, String email);
    SharedNoteResponse publishFromPersonalNote(long personalNoteId, String email);
    SharedNoteResponse updateSharedNote(long sharedNoteId, SharedNoteRequest request, String email);
    void deleteSharedNote(long sharedNoteId, String email);
    List<SharedNoteResponse> getFeed(Long subjectId, YearLevel filterYear, String email);
    SharedNoteDetailResponse getSharedNoteDetail(long sharedNoteId, String email);
    CommentResponse addComment(long sharedNoteId, CommentRequest request, String email);
    CommentResponse updateComment(long commentId, CommentRequest request, String email);
    void deleteComment(long commentId, String email);
    ReactionSummaryResponse toggleReaction(long sharedNoteId, ReactionType type, String email);
    void reportSharedNote(long sharedNoteId, ReportRequest request, String email);
    List<SharedNoteResponse> getAllSharedNotesForAdmin(String adminEmail);
    List<ReportResponse> getReportsForAdmin(ReportStatus status, String adminEmail);
    ReportResponse moderateReport(long reportId, ModerationRequest request, String adminEmail);
    void setNoteVisibility(long sharedNoteId, boolean hidden, String adminEmail);
}
