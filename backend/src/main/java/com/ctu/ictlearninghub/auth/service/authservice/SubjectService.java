package com.ctu.ictlearninghub.auth.service.authservice;

import com.ctu.ictlearninghub.auth.dto.m2dto.SubjectRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.SubjectResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;

import java.util.List;

public interface SubjectService {
    public List<SubjectResponse> getAccessibleSubjects(User currentUser);
    public SubjectResponse getSubject(Long id, User currentUser);
    public SubjectResponse createSubject(Long id, SubjectRequest request);
    public SubjectResponse updateSubject(Long id, SubjectRequest request);
    public void deleteSubject(Long id);
}
