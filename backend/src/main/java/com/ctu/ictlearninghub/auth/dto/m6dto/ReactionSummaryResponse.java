package com.ctu.ictlearninghub.auth.dto.m6dto;

import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;

import java.util.Map;

public class ReactionSummaryResponse {
    private final Long sharedNoteId;
    private final Map<ReactionType, Long> reactions;
    private final ReactionType currentUserReaction;

    public ReactionSummaryResponse(Long sharedNoteId, Map<ReactionType, Long> reactions,
                                   ReactionType currentUserReaction) {
        this.sharedNoteId = sharedNoteId;
        this.reactions = Map.copyOf(reactions);
        this.currentUserReaction = currentUserReaction;
    }

    public Long getSharedNoteId() { return sharedNoteId; }
    public Map<ReactionType, Long> getReactions() { return reactions; }
    public ReactionType getCurrentUserReaction() { return currentUserReaction; }
}
