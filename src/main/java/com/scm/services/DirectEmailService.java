package com.scm.services;

import com.scm.dto.EmailSendRequest;

public interface DirectEmailService {

    void sendEmailAsync(EmailSendRequest request, String fromAddress);

}
