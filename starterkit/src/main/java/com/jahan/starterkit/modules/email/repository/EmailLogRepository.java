package com.jahan.starterkit.modules.email.repository;

import com.jahan.starterkit.modules.email.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    // ===== Find Methods =====

    List<EmailLog> findByRecipientEmail(String email);

    List<EmailLog> findByStatus(String status);

    List<EmailLog> findBySentAtBetween(LocalDateTime start, LocalDateTime end);

    // ===== Count Methods =====

    long countByStatus(String status);  // ← اضافه شد

    long countByStatusAndSentAtAfter(String status, LocalDateTime date);

    // ===== Custom Query Methods =====

    @Query("SELECT COUNT(e) FROM EmailLog e WHERE e.status = :status AND e.recipientEmail = :email")
    long countByStatusAndEmail(@Param("status") String status, @Param("email") String email);

    @Query("SELECT COUNT(e) FROM EmailLog e WHERE e.status = 'FAILED' AND e.createdAt > :since")
    long countFailedSince(@Param("since") LocalDateTime since);
}