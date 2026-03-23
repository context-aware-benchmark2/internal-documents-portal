package com.internaldocuments.portal.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Service
public class AuthService {

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateAccessToken() {
        return UUID.randomUUID().toString().replace("-", "") + "-" + System.currentTimeMillis();
    }

    public String generateResetToken() {
        byte[] bytes = new byte[18];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String generateTemporaryPassword() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        StringBuilder value = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            value.append(alphabet.charAt(secureRandom.nextInt(alphabet.length())));
        }
        return value.toString();
    }
}
