package com.projects.complaintManagementSystem.repository;

import com.projects.complaintManagementSystem.entity.UserFcmToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserFcmTokenRepository extends JpaRepository<UserFcmToken, Long> {
    Optional<UserFcmToken> findByToken(String token);
    List<UserFcmToken> findByUserIdAndActiveTrue(Long userId);
    void deleteByToken(String token);
}