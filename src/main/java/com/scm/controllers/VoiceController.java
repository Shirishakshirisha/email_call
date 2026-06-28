package com.scm.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.scm.helpers.Helper;
import com.twilio.jwt.accesstoken.AccessToken;
import com.twilio.jwt.accesstoken.VoiceGrant;
import com.twilio.twiml.VoiceResponse;
import com.twilio.twiml.voice.Dial;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.twiml.app.sid}")
    private String twimlAppSid;

    @Value("${twilio.api.key.sid:${twilio.account.sid}}")
    private String apiKeySid;

    @Value("${twilio.api.key.secret:${twilio.auth.token}}")
    private String apiKeySecret;

    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> generateToken(Authentication authentication) {
        String identity = Helper.getEmailOfLoggedInUser(authentication);

        VoiceGrant voiceGrant = new VoiceGrant();
        voiceGrant.setOutgoingApplicationSid(twimlAppSid);
        voiceGrant.setIncomingAllow(true);

        AccessToken accessToken = new AccessToken.Builder(accountSid, apiKeySid, apiKeySecret)
                .identity(identity)
                .grant(voiceGrant)
                .build();

        return ResponseEntity.ok(Map.of("token", accessToken.toJwt()));
    }

    @PostMapping(value = "/connect", produces = MediaType.APPLICATION_XML_VALUE)
    public String connectCall(@RequestParam(value = "To", required = false) String to) {
        VoiceResponse.Builder responseBuilder = new VoiceResponse.Builder();

        if (to != null && !to.isBlank()) {
            Dial dial = new Dial.Builder(to.trim()).build();
            responseBuilder.dial(dial);
        } else {
            responseBuilder.say(new com.twilio.twiml.voice.Say.Builder(
                    "No destination number was provided.").build());
        }

        return responseBuilder.build().toXml();
    }

}
