package com.ctu.ictlearninghub.auth.repository.teacherrepo;

import com.ctu.ictlearninghub.auth.entity.teacherentity.TeacherClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherClassRepository extends JpaRepository<TeacherClass, Long> {
    List<TeacherClass> findByTeacher_IdOrderByCreatedAtDesc(Long teacherId);
    Optional<TeacherClass> findByIdAndTeacher_Id(Long id, Long teacherId);
}
