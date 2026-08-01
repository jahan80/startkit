package com.jahan.starterkit.modules.email.controller;

import com.jahan.starterkit.modules.email.entity.EmailLog;
import com.jahan.starterkit.modules.email.repository.EmailLogRepository;
import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/email-logs")
public class EmailLogController {

    private final EmailLogRepository emailLogRepository;

    public EmailLogController(EmailLogRepository emailLogRepository) {
        this.emailLogRepository = emailLogRepository;
    }

    /**
     * دریافت همه لاگ‌های ایمیل
     */
    @GetMapping
    public ApiResponse<List<EmailLog>> getAllLogs() {
        List<EmailLog> logs = emailLogRepository.findAll();
        return new ApiResponse<>(true, "Email logs fetched successfully.", logs);
    }

    /**
     * دریافت لاگ‌های یک ایمیل خاص
     */
    @GetMapping("/email/{email}")
    public ApiResponse<List<EmailLog>> getLogsByEmail(@PathVariable String email) {
        List<EmailLog> logs = emailLogRepository.findByRecipientEmail(email);
        return new ApiResponse<>(true, "Email logs fetched successfully.", logs);
    }

    /**
     * دریافت لاگ‌های با وضعیت خاص (SENT, FAILED, PENDING)
     */
    @GetMapping("/status/{status}")
    public ApiResponse<List<EmailLog>> getLogsByStatus(@PathVariable String status) {
        List<EmailLog> logs = emailLogRepository.findByStatus(status.toUpperCase());
        return new ApiResponse<>(true, "Email logs fetched successfully.", logs);
    }

    /**
     * آمار لاگ‌های ایمیل
     */
    @GetMapping("/stats")
    public ApiResponse<EmailStats> getStats() {
        long total = emailLogRepository.count();
        long sent = emailLogRepository.countByStatus("SENT");
        long failed = emailLogRepository.countByStatus("FAILED");
        long pending = emailLogRepository.countByStatus("PENDING");

        EmailStats stats = new EmailStats(total, sent, failed, pending);
        return new ApiResponse<>(true, "Email stats fetched successfully.", stats);
    }

    /**
     * آمار لاگ‌های یک ایمیل خاص
     */
    @GetMapping("/stats/email/{email}")
    public ApiResponse<EmailStats> getStatsByEmail(@PathVariable String email) {
        long total = emailLogRepository.countByStatusAndEmail(null, email);
        long sent = emailLogRepository.countByStatusAndEmail("SENT", email);
        long failed = emailLogRepository.countByStatusAndEmail("FAILED", email);

        EmailStats stats = new EmailStats(total, sent, failed, 0);
        return new ApiResponse<>(true, "Email stats fetched successfully.", stats);
    }

    /**
     * تعداد ایمیل‌های ناموفق در ۲۴ ساعت گذشته
     */
    @GetMapping("/stats/failed-recent")
    public ApiResponse<Long> getRecentFailed() {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        long count = emailLogRepository.countFailedSince(since);
        return new ApiResponse<>(true, "Recent failed emails count fetched successfully.", count);
    }

    // ===== Inner Class for Stats =====

    public static class EmailStats {
        private final long total;
        private final long sent;
        private final long failed;
        private final long pending;

        public EmailStats(long total, long sent, long failed, long pending) {
            this.total = total;
            this.sent = sent;
            this.failed = failed;
            this.pending = pending;
        }

        public long getTotal() { return total; }
        public long getSent() { return sent; }
        public long getFailed() { return failed; }
        public long getPending() { return pending; }
    }
}