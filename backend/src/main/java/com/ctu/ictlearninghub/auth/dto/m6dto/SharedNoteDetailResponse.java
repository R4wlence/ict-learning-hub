package com.ctu.ictlearninghub.auth.dto.m6dto;

import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;

import java.util.List;

public class SharedNoteDetailResponse {
    private final SharedNoteResponse note;
    private final List<CommentResponse> comments;
    private final ReactionType currentUserReaction;

    public SharedNoteDetailResponse(SharedNoteResponse note, List<CommentResponse> comments,
                                    ReactionType currentUserReaction) {
        this.note = note;
        this.comments = List.copyOf(comments);
        this.currentUserReaction = currentUserReaction;
    }

    public SharedNoteResponse getNote() { return note; }
    public List<CommentResponse> getComments() { return comments; }
    public ReactionType getCurrentUserReaction() { return currentUserReaction; }
}
