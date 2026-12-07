package com.ctu.ictlearninghub.auth.service.teacherservice;

import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassRequest;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherStudentProgressResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;

import java.util.List;

public interface TeacherService {
    TeacherClassResponse createClass(TeacherClassRequest request, User teacher);
    List<TeacherClassResponse> getClasses(User teacher);
    TeacherClassResponse addStudent(Long classId, String studentId, User teacher);
    TeacherClassResponse removeStudent(Long classId, String studentId, User teacher);
    TeacherStudentProgressResponse getStudentProgress(Long classId, String studentId, User teacher);
}
