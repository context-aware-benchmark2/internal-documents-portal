package com.internaldocuments.portal.controller;

import com.internaldocuments.portal.model.RoleType;
import com.internaldocuments.portal.model.UserAccount;
import com.internaldocuments.portal.service.DocumentService;
import com.internaldocuments.portal.service.UserAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DocumentService documentService;
    private final UserAccountService userAccountService;

    public DashboardController(DocumentService documentService, UserAccountService userAccountService) {
        this.documentService = documentService;
        this.userAccountService = userAccountService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication authentication, HttpSession session, Model model) {
        String sessionAccessToken = (String) session.getAttribute("SESSION_ACCESS_TOKEN");
        String email = authentication.getName();
        boolean valid = userAccountService.validateAccessTokenForEmail(email, sessionAccessToken);
        if (!valid) {
            userAccountService.registerAccessTokenValidationFailure(email);
            session.invalidate();
            return "redirect:/login?error=true";
        }

        UserAccount user = userAccountService.findByEmail(authentication.getName());
        boolean isAdministrator = user.getRole() == RoleType.administrator;
        model.addAttribute("currentUser", user);
        model.addAttribute("isAdministrator", isAdministrator);
        model.addAttribute("documentCount", documentService.countDocuments());
        model.addAttribute("userCount", userAccountService.countUsers());
        model.addAttribute("pageTitle", "Dashboard");
        return "dashboard";
    }
}
