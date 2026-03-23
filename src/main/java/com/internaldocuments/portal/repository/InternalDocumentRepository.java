package com.internaldocuments.portal.repository;

import com.internaldocuments.portal.model.DocumentVisibility;
import com.internaldocuments.portal.model.InternalDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InternalDocumentRepository extends JpaRepository<InternalDocument, Long> {
    List<InternalDocument> findAllByVisibility(DocumentVisibility visibility);
}
