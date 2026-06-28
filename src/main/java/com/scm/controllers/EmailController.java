package com.scm.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.scm.dto.EmailSendRequest;
import com.scm.helpers.Helper;
import com.scm.services.DirectEmailService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private DirectEmailService directEmailService;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendEmail(
            @Valid @RequestBody EmailSendRequest request,
            BindingResult bindingResult,
            Authentication authentication) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "message", "Invalid email request payload"));
        }

        String senderEmail = Helper.getEmailOfLoggedInUser(authentication);
        directEmailService.sendEmailAsync(request, mailUsername);

        return ResponseEntity.accepted()
                .body(Map.of(
                        "status", "success",
                        "message", "Email queued for delivery",
                        "sentBy", senderEmail));
    }

}
