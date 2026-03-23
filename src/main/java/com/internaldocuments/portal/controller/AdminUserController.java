package com.internaldocuments.portal.controller;

import com.internaldocuments.portal.model.RoleType;
import com.internaldocuments.portal.model.UserAccount;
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
public class AdminUserController {

    private final UserAccountService userAccountService;

    public AdminUserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/admin/users")
    public String listUsers(Authentication authentication, HttpSession session, Model model) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount currentUser = userAccountService.findByEmail(authentication.getName());
        List<UserAccount> users = userAccountService.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("pageTitle", "User Management");
        return "admin/users/list";
    }

    @GetMapping("/admin/users/new")
    public String newUserForm(Authentication authentication, HttpSession session, Model model) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount currentUser = userAccountService.findByEmail(authentication.getName());
        model.addAttribute("roles", RoleType.values());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("pageTitle", "Create User");
        return "admin/users/form";
    }

    @PostMapping("/admin/users")
    public String createUser(@RequestParam String fullName,
                             @RequestParam String email,
                             @RequestParam RoleType role,
                             @RequestParam(required = false) String password,
                             @RequestParam(required = false) String temporaryPassword,
                             @RequestParam(required = false) String active,
                             Authentication authentication,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount currentUser = userAccountService.findByEmail(authentication.getName());
        boolean activeFlag = active != null;
        userAccountService.createUser(fullName, email, role, password, temporaryPassword, activeFlag, currentUser.getEmail());
        redirectAttributes.addFlashAttribute("successMessage", "User created successfully.");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/reset")
    public String resetAccess(@PathVariable Long id,
                              @RequestParam String resetToken,
                              Authentication authentication,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!hasValidSessionAccessToken(authentication, session)) {
            return "redirect:/login?error=true";
        }
        UserAccount currentUser = userAccountService.findByEmail(authentication.getName());
        try {
            userAccountService.resetAccess(id, resetToken, currentUser.getEmail());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Reset token validation failed for selected user.");
            return "redirect:/admin/users";
        }
        redirectAttributes.addFlashAttribute("successMessage", "User access reset completed.");
        return "redirect:/admin/users";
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
