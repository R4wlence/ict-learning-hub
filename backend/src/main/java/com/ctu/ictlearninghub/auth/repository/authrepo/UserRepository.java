package com.ctu.ictlearninghub.auth.repository.authrepo;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByStudentId(String studentId);

    @Query("select user from User user where user.studentId = :studentId and user.role = :role and user.isVerified = true")
    Optional<User> findVerifiedStudentByStudentId(@Param("studentId") String studentId, @Param("role") Role role);

    @Query("select user from User user where user.role = :role and user.isVerified = false order by user.createdAt")
    List<User> findUnverifiedUsersByRole(@Param("role") Role role);

    @Query("select user from User user where user.role = :role and user.isVerified = true " +
            "and (lower(user.fullName) like :pattern or lower(coalesce(user.studentId, '')) like :pattern) " +
            "order by user.fullName")
    List<User> searchVerifiedUsersByRole(@Param("role") Role role, @Param("pattern") String pattern);
}
