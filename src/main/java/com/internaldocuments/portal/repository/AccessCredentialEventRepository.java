package com.internaldocuments.portal.repository;

import com.internaldocuments.portal.model.AccessCredentialEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessCredentialEventRepository extends JpaRepository<AccessCredentialEvent, Long> {
}
