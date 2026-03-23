package com.internaldocuments.portal.repository;

import com.internaldocuments.portal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findByEmailAndAccessToken(String email, String accessToken);
}
