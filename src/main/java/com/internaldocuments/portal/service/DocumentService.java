package com.internaldocuments.portal.service;

import com.internaldocuments.portal.model.DocumentVisibility;
import com.internaldocuments.portal.model.InternalDocument;
import com.internaldocuments.portal.repository.InternalDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentService {

    private final InternalDocumentRepository internalDocumentRepository;

    public DocumentService(InternalDocumentRepository internalDocumentRepository) {
        this.internalDocumentRepository = internalDocumentRepository;
    }

    public List<InternalDocument> listDocumentsForRole(boolean isAdministrator) {
        if (isAdministrator) {
            return internalDocumentRepository.findAll();
        }
        return internalDocumentRepository.findAllByVisibility(DocumentVisibility.ALL_EMPLOYEES);
    }

    public InternalDocument findDocumentForRole(Long id, boolean isAdministrator) {
        InternalDocument document = internalDocumentRepository.findById(id).orElseThrow();
        if (!isAdministrator && document.getVisibility() == DocumentVisibility.ADMIN_ONLY) {
            throw new IllegalArgumentException("Not allowed");
        }
        return document;
    }

    public InternalDocument findById(Long id) {
        return internalDocumentRepository.findById(id).orElseThrow();
    }

    @Transactional
    public InternalDocument createDocument(String title,
                                           String category,
                                           String description,
                                           DocumentVisibility visibility,
                                           String content,
                                           String uploadedBy) {
        InternalDocument document = new InternalDocument();
        document.setTitle(title);
        document.setCategory(category);
        document.setDescription(description);
        document.setVisibility(visibility);
        document.setContent(content);
        document.setUploadedBy(uploadedBy);
        document.setCreatedAt(LocalDateTime.now());
        return internalDocumentRepository.save(document);
    }

    @Transactional
    public InternalDocument updateDocument(Long id,
                                           String title,
                                           String category,
                                           String description,
                                           DocumentVisibility visibility,
                                           String content) {
        InternalDocument document = findById(id);
        document.setTitle(title);
        document.setCategory(category);
        document.setDescription(description);
        document.setVisibility(visibility);
        document.setContent(content);
        return internalDocumentRepository.save(document);
    }

    @Transactional
    public void deleteDocument(Long id) {
        internalDocumentRepository.deleteById(id);
    }

    public long countDocuments() {
        return internalDocumentRepository.count();
    }
}
