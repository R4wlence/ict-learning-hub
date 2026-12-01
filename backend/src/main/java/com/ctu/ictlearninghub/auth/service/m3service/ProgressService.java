package com.ctu.ictlearninghub.auth.service.m3service;

import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressResponse;
import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressUpdateRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;

import java.util.List;

public interface ProgressService {
    public ProgressResponse getMaterial(Long materialId, User currentUser);
    public ProgressResponse updateReadingPosition(Long materialId, ProgressUpdateRequest request, User currentUser);
    public ProgressResponse markMaterialCompleted(Long materialId, User currentUser);
    public List<ProgressResponse> getRecentlyAccessed(User currentUser);
}
