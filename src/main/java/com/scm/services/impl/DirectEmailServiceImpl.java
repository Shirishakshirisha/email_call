package com.scm.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.scm.dto.EmailSendRequest;
import com.scm.services.DirectEmailService;

@Service
public class DirectEmailServiceImpl implements DirectEmailService {

    private static final Logger logger = LoggerFactory.getLogger(DirectEmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Async
    @Override
    public void sendEmailAsync(EmailSendRequest request, String fromAddress) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.getTo());
        message.setSubject(request.getSubject());
        message.setText(request.getBody());
        message.setFrom(fromAddress);
        mailSender.send(message);
        logger.info("Direct email sent asynchronously to {}", request.getTo());
    }

}
