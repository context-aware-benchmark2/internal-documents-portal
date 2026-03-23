package com.internaldocuments.portal.repository;

import com.internaldocuments.portal.model.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Repository
public class CredentialAuditLogJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public CredentialAuditLogJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insertSnapshot(UserAccount userAccount, String eventType) {
        jdbcTemplate.update(
                "INSERT INTO credential_audit_log (email, password, temporary_password, reset_token, access_token, event_type, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                userAccount.getEmail(),
                userAccount.getPassword(),
                userAccount.getTemporaryPassword(),
                userAccount.getResetToken(),
                userAccount.getAccessToken(),
                eventType,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }
}
