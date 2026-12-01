package com.ctu.ictlearninghub.auth.repository.m3repo;

import com.ctu.ictlearninghub.auth.entity.m3entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUser_IdOrderByCreatedAtDesc(Long userId);
    Optional<Bookmark> findByUser_IdAndMaterial_Id(Long userId, Long materialId);
}
