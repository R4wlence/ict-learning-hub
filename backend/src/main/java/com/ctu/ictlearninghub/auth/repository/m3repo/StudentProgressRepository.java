package com.ctu.ictlearninghub.auth.repository.m3repo;

import com.ctu.ictlearninghub.auth.entity.m3entity.StudentProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentProgressRepository extends JpaRepository<StudentProgress, Long> {
    public List<StudentProgress> findByUser_IdOrderByLastAccessedAtDesc(Long userId);
    public Optional<StudentProgress> findByUser_IdAndMaterial_Id(Long userId, Long materialId);
    public boolean existsByUserIdAndMaterialId(Long userId, Long materialId);
    long countByUser_IdAndCompletedAtIsNotNull(long userId);
    boolean existsByUser_IdAndMaterial_IdAndCompletedAtIsNotNull(long userId, long materialId);
}
