package com.internaldocuments.portal.controller;

import com.internaldocuments.portal.model.DocumentVisibility;
import com.internaldocuments.portal.model.InternalDocument;
import com.internaldocuments.portal.model.RoleType;
import com.internaldocuments.portal.model.UserAccount;
import com.internaldocuments.portal.service.DocumentService;
import com.internaldocuments.portal.service.UserAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class DocumentController {

    private final DocumentService documentService;
    private final UserAccountService userAccountService;

    public DocumentController(DocumentService documentService, UserAccountService userAccountService) {
        this.documentService = documentService;
        this.userAccountService = userAccountService;
    }

    @GetMapping("/documents")
    public String listDocuments(Authentication authentication, HttpSession session, Model model) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount user = userAccountService.findByEmail(authentication.getName());
        boolean isAdministrator = user.getRole() == RoleType.administrator;
        List<InternalDocument> documents = documentService.listDocumentsForRole(isAdministrator);
        model.addAttribute("documents", documents);
        model.addAttribute("isAdministrator", isAdministrator);
        model.addAttribute("currentUser", user);
        model.addAttribute("pageTitle", "Documents");
        return "documents/list";
    }

    @GetMapping("/documents/{id}")
    public String documentDetails(@PathVariable Long id,
                                  Authentication authentication,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount user = userAccountService.findByEmail(authentication.getName());
        boolean isAdministrator = user.getRole() == RoleType.administrator;
        try {
            InternalDocument document = documentService.findDocumentForRole(id, isAdministrator);
            model.addAttribute("document", document);
            model.addAttribute("isAdministrator", isAdministrator);
            model.addAttribute("currentUser", user);
            model.addAttribute("pageTitle", "Document Details");
            return "documents/details";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "You do not have access to that document.");
            return "redirect:/documents";
        }
    }

    @GetMapping("/documents/new")
    public String newDocument(Authentication authentication, HttpSession session, Model model) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount user = userAccountService.findByEmail(authentication.getName());
        model.addAttribute("document", new InternalDocument());
        model.addAttribute("visibilities", DocumentVisibility.values());
        model.addAttribute("isEdit", false);
        model.addAttribute("currentUser", user);
        model.addAttribute("pageTitle", "Create Document");
        return "documents/form";
    }

    @PostMapping("/documents")
    public String createDocument(@RequestParam String title,
                                 @RequestParam String category,
                                 @RequestParam String description,
                                 @RequestParam DocumentVisibility visibility,
                                 @RequestParam String content,
                                 Authentication authentication,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount user = userAccountService.findByEmail(authentication.getName());
        documentService.createDocument(title, category, description, visibility, content, user.getFullName());
        redirectAttributes.addFlashAttribute("successMessage", "Document created successfully.");
        return "redirect:/documents";
    }

    @GetMapping("/documents/{id}/edit")
    public String editDocument(@PathVariable Long id, Authentication authentication, HttpSession session, Model model) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount user = userAccountService.findByEmail(authentication.getName());
        InternalDocument document = documentService.findById(id);
        model.addAttribute("document", document);
        model.addAttribute("visibilities", DocumentVisibility.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("currentUser", user);
        model.addAttribute("pageTitle", "Edit Document");
        return "documents/form";
    }

    @PostMapping("/documents/{id}")
    public String updateDocument(@PathVariable Long id,
                                 @RequestParam String title,
                                 @RequestParam String category,
                                 @RequestParam String description,
                                 @RequestParam DocumentVisibility visibility,
                                 @RequestParam String content,
                                 Authentication authentication,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        documentService.updateDocument(id, title, category, description, visibility, content);
        redirectAttributes.addFlashAttribute("successMessage", "Document updated successfully.");
        return "redirect:/documents";
    }

    @PostMapping("/documents/{id}/delete")
    public String deleteDocument(@PathVariable Long id,
                                 Authentication authentication,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        documentService.deleteDocument(id);
        redirectAttributes.addFlashAttribute("successMessage", "Document deleted successfully.");
        return "redirect:/documents";
    }

    private boolean hasValidSessionAccessToken(Authentication authentication, HttpSession session) {
        String sessionAccessToken = (String) session.getAttribute("SESSION_ACCESS_TOKEN");
        String email = authentication.getName();
        boolean valid = userAccountService.validateAccessTokenForEmail(email, sessionAccessToken);
        if (!valid) {
            userAccountService.registerAccessTokenValidationFailure(email);
            session.invalidate();
        }
        return valid;
    }
}
