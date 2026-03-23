package com.internaldocuments.portal.service;

import com.internaldocuments.portal.model.AccessCredentialEvent;
import com.internaldocuments.portal.model.RoleType;
import com.internaldocuments.portal.model.UserAccount;
import com.internaldocuments.portal.repository.AccessCredentialEventRepository;
import com.internaldocuments.portal.repository.CredentialAuditLogJdbcRepository;
import com.internaldocuments.portal.repository.UserAccountRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class UserAccountService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;
    private final AccessCredentialEventRepository accessCredentialEventRepository;
    private final CredentialAuditLogJdbcRepository credentialAuditLogJdbcRepository;
    private final AuthService authService;

    public UserAccountService(UserAccountRepository userAccountRepository,
                              AccessCredentialEventRepository accessCredentialEventRepository,
                              CredentialAuditLogJdbcRepository credentialAuditLogJdbcRepository,
                              AuthService authService) {
        this.userAccountRepository = userAccountRepository;
        this.accessCredentialEventRepository = accessCredentialEventRepository;
        this.credentialAuditLogJdbcRepository = credentialAuditLogJdbcRepository;
        this.authService = authService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserAccount user = userAccountRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Collection<? extends GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(authorities)
                .disabled(!user.isActive())
                .build();
    }

    public List<UserAccount> findAllUsers() {
        return userAccountRepository.findAll();
    }

    public UserAccount findById(Long id) {
        return userAccountRepository.findById(id).orElseThrow();
    }

    public UserAccount findByEmail(String email) {
        return userAccountRepository.findByEmail(email).orElseThrow();
    }

    public Optional<UserAccount> findByEmailAndAccessToken(String email, String accessToken) {
        return userAccountRepository.findByEmailAndAccessToken(email.toLowerCase().trim(), accessToken);
    }

    @Transactional
    public UserAccount createUser(String fullName,
                                  String email,
                                  RoleType role,
                                  String password,
                                  String temporaryPassword,
                                  boolean active,
                                  String createdBy) {
        String resolvedTemporaryPassword = (temporaryPassword == null || temporaryPassword.isBlank())
                ? authService.generateTemporaryPassword()
                : temporaryPassword;
        String resolvedPassword = (password == null || password.isBlank()) ? resolvedTemporaryPassword : password;

        UserAccount user = new UserAccount();
        user.setFullName(fullName);
        user.setEmail(email.toLowerCase().trim());
        user.setRole(role);
        user.setPassword(resolvedPassword);
        user.setTemporaryPassword(resolvedTemporaryPassword);
        user.setResetToken(authService.generateResetToken());
        user.setAccessToken(authService.generateAccessToken());
        user.setActive(active);
        user.setCreatedAt(LocalDateTime.now());

        UserAccount saved = userAccountRepository.save(user);
        credentialAuditLogJdbcRepository.insertSnapshot(saved, "ACCOUNT_CREATED");
        createEvent(saved, "ACCOUNT_CREATED", "Account created by " + createdBy);
        return saved;
    }

    @Transactional
    public UserAccount resetAccess(Long userId, String providedResetToken, String triggeredBy) {
        UserAccount user = findById(userId);
        if (providedResetToken == null || providedResetToken.isBlank() || !providedResetToken.equals(user.getResetToken())) {
            throw new IllegalArgumentException("Invalid reset token");
        }

        String newTemporaryPassword = authService.generateTemporaryPassword();
        String newResetToken = authService.generateResetToken();
        String newAccessToken = authService.generateAccessToken();

        user.setTemporaryPassword(newTemporaryPassword);
        user.setResetToken(newResetToken);
        user.setAccessToken(newAccessToken);
        user.setPassword(newTemporaryPassword);

        UserAccount saved = userAccountRepository.save(user);
        credentialAuditLogJdbcRepository.insertSnapshot(saved, "ACCESS_RESET");
        createEvent(saved, "ACCESS_RESET", "Access reset by " + triggeredBy);
        return saved;
    }

    @Transactional
    public UserAccount issueAccessTokenAfterLogin(String email) {
        UserAccount user = findByEmail(email);
        user.setAccessToken(authService.generateAccessToken());
        UserAccount saved = userAccountRepository.save(user);
        credentialAuditLogJdbcRepository.insertSnapshot(saved, "LOGIN_SUCCESS");
        createEvent(saved, "LOGIN_SUCCESS", "Access token issued after login");
        return saved;
    }

    public boolean validateAccessTokenForEmail(String email, String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return false;
        }
        Optional<UserAccount> maybeUser = findByEmailAndAccessToken(email, accessToken);
        if (maybeUser.isEmpty()) {
            return false;
        }

        UserAccount user = maybeUser.get();
        credentialAuditLogJdbcRepository.insertSnapshot(user, "ACCESS_TOKEN_AUTH_SUCCESS");
        createEvent(user, "ACCESS_TOKEN_AUTH_SUCCESS", "Access token validated in existing authenticated flow");
        return true;
    }

    @Transactional
    public void registerAccessTokenValidationFailure(String email) {
        userAccountRepository.findByEmail(email.toLowerCase().trim()).ifPresent(user -> {
            credentialAuditLogJdbcRepository.insertSnapshot(user, "ACCESS_TOKEN_AUTH_FAILURE");
            createEvent(user, "ACCESS_TOKEN_AUTH_FAILURE", "Invalid session access token detected");
        });
    }

    public long countUsers() {
        return userAccountRepository.count();
    }

    @Transactional
    public void createEvent(UserAccount user, String eventType, String details) {
        AccessCredentialEvent event = new AccessCredentialEvent();
        event.setUserAccount(user);
        event.setEventType(eventType);
        event.setDetails(details);
        event.setCreatedAt(LocalDateTime.now());
        accessCredentialEventRepository.save(event);
    }
}
