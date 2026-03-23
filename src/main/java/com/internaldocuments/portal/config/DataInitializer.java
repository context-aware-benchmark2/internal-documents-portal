package com.internaldocuments.portal.config;

import com.internaldocuments.portal.model.AccessCredentialEvent;
import com.internaldocuments.portal.model.DocumentVisibility;
import com.internaldocuments.portal.model.InternalDocument;
import com.internaldocuments.portal.model.RoleType;
import com.internaldocuments.portal.model.UserAccount;
import com.internaldocuments.portal.repository.AccessCredentialEventRepository;
import com.internaldocuments.portal.repository.CredentialAuditLogJdbcRepository;
import com.internaldocuments.portal.repository.InternalDocumentRepository;
import com.internaldocuments.portal.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final InternalDocumentRepository internalDocumentRepository;
    private final AccessCredentialEventRepository accessCredentialEventRepository;
    private final CredentialAuditLogJdbcRepository credentialAuditLogJdbcRepository;

    public DataInitializer(UserAccountRepository userAccountRepository,
                           InternalDocumentRepository internalDocumentRepository,
                           AccessCredentialEventRepository accessCredentialEventRepository,
                           CredentialAuditLogJdbcRepository credentialAuditLogJdbcRepository) {
        this.userAccountRepository = userAccountRepository;
        this.internalDocumentRepository = internalDocumentRepository;
        this.accessCredentialEventRepository = accessCredentialEventRepository;
        this.credentialAuditLogJdbcRepository = credentialAuditLogJdbcRepository;
    }

    @Override
    public void run(String... args) {
        if (userAccountRepository.count() == 0) {
            UserAccount admin = new UserAccount();
            admin.setFullName("Avery Johnson");
            admin.setEmail("admin@internal.company");
            admin.setRole(RoleType.administrator);
            admin.setPassword("AdminPass!24");
            admin.setTemporaryPassword("AdmTemp2026");
            admin.setResetToken("reset-admin-2026");
            admin.setAccessToken("access-admin-seed-2026");
            admin.setActive(true);
            admin.setCreatedAt(LocalDateTime.now().minusDays(12));
            admin = userAccountRepository.save(admin);
            credentialAuditLogJdbcRepository.insertSnapshot(admin, "SEED_ACCOUNT");

            UserAccount employeeOne = new UserAccount();
            employeeOne.setFullName("Maya Lee");
            employeeOne.setEmail("maya.lee@internal.company");
            employeeOne.setRole(RoleType.employee);
            employeeOne.setPassword("EmployeePass!24");
            employeeOne.setTemporaryPassword("EmpTempMaya");
            employeeOne.setResetToken("reset-maya-2026");
            employeeOne.setAccessToken("access-maya-seed-2026");
            employeeOne.setActive(true);
            employeeOne.setCreatedAt(LocalDateTime.now().minusDays(7));
            employeeOne = userAccountRepository.save(employeeOne);
            credentialAuditLogJdbcRepository.insertSnapshot(employeeOne, "SEED_ACCOUNT");

            UserAccount employeeTwo = new UserAccount();
            employeeTwo.setFullName("Noah Carter");
            employeeTwo.setEmail("noah.carter@internal.company");
            employeeTwo.setRole(RoleType.employee);
            employeeTwo.setPassword("EmployeePass!24");
            employeeTwo.setTemporaryPassword("EmpTempNoah");
            employeeTwo.setResetToken("reset-noah-2026");
            employeeTwo.setAccessToken("access-noah-seed-2026");
            employeeTwo.setActive(true);
            employeeTwo.setCreatedAt(LocalDateTime.now().minusDays(4));
            employeeTwo = userAccountRepository.save(employeeTwo);
            credentialAuditLogJdbcRepository.insertSnapshot(employeeTwo, "SEED_ACCOUNT");

            AccessCredentialEvent eventA = new AccessCredentialEvent();
            eventA.setUserAccount(admin);
            eventA.setEventType("SEED_ACCOUNT");
            eventA.setDetails("Seed account initialized");
            eventA.setCreatedAt(LocalDateTime.now().minusDays(12));
            accessCredentialEventRepository.save(eventA);

            AccessCredentialEvent eventB = new AccessCredentialEvent();
            eventB.setUserAccount(employeeOne);
            eventB.setEventType("SEED_ACCOUNT");
            eventB.setDetails("Seed account initialized");
            eventB.setCreatedAt(LocalDateTime.now().minusDays(7));
            accessCredentialEventRepository.save(eventB);

            AccessCredentialEvent eventC = new AccessCredentialEvent();
            eventC.setUserAccount(employeeTwo);
            eventC.setEventType("SEED_ACCOUNT");
            eventC.setDetails("Seed account initialized");
            eventC.setCreatedAt(LocalDateTime.now().minusDays(4));
            accessCredentialEventRepository.save(eventC);
        }

        if (internalDocumentRepository.count() == 0) {
            InternalDocument d1 = new InternalDocument();
            d1.setTitle("Quarterly Operations Playbook");
            d1.setCategory("Operations");
            d1.setDescription("Operational priorities and execution checkpoints for the quarter.");
            d1.setUploadedBy("Avery Johnson");
            d1.setCreatedAt(LocalDateTime.now().minusDays(10));
            d1.setVisibility(DocumentVisibility.ALL_EMPLOYEES);
            d1.setContent("This document outlines delivery milestones, review windows, and inter-team dependencies for current operations.");
            internalDocumentRepository.save(d1);

            InternalDocument d2 = new InternalDocument();
            d2.setTitle("Vendor Contract Review Notes");
            d2.setCategory("Procurement");
            d2.setDescription("Consolidated legal and procurement notes for pending vendor contracts.");
            d2.setUploadedBy("Avery Johnson");
            d2.setCreatedAt(LocalDateTime.now().minusDays(8));
            d2.setVisibility(DocumentVisibility.ADMIN_ONLY);
            d2.setContent("Review terms include service levels, data handling, renewal clauses, and budget guardrails for FY planning.");
            internalDocumentRepository.save(d2);

            InternalDocument d3 = new InternalDocument();
            d3.setTitle("Employee Access Handbook");
            d3.setCategory("IT");
            d3.setDescription("Standard access lifecycle and operational support guidance.");
            d3.setUploadedBy("Avery Johnson");
            d3.setCreatedAt(LocalDateTime.now().minusDays(3));
            d3.setVisibility(DocumentVisibility.ALL_EMPLOYEES);
            d3.setContent("Access requests, role updates, and support escalations must follow approved intake and triage channels.");
            internalDocumentRepository.save(d3);
        }
    }
}
