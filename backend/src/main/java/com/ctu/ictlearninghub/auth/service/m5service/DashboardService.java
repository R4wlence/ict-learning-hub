package com.ctu.ictlearninghub.auth.service.m5service;

import com.ctu.ictlearninghub.auth.dto.m5dto.StudentDashboardResponse;

public interface DashboardService {
    StudentDashboardResponse getStudentDashboard(String studentEmail);
}
