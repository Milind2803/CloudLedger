package com.cloudledger.service;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class EmailService {
    private final ObjectProvider<JavaMailSender> sender;
    private final boolean enabled;
    private final String from;

    public EmailService(ObjectProvider<JavaMailSender> sender,
                        @Value("${app.mail.enabled}") boolean enabled,
                        @Value("${app.mail.from}") String from) {
        this.sender = sender;
        this.enabled = enabled;
        this.from = from;
    }

    public boolean send(String to, String subject, String body) {
        return sendWithAttachments(to, subject, body, Map.of());
    }

    /** Returns true only if the e-mail was really sent. When mail is disabled the message is just logged. */
    public boolean sendWithAttachments(String to, String subject, String body, Map<String, byte[]> files) {
        if (!enabled) {
            log.info("[mail disabled] To: {} | Subject: {} | {}", to, subject, body);
            return false;
        }
        try {
            JavaMailSender s = sender.getIfAvailable();
            if (s == null) {
                return false;
            }
            MimeMessage m = s.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(m, true, "UTF-8");
            h.setFrom(from);
            h.setTo(to);
            h.setSubject(subject);
            h.setText(body);
            for (Map.Entry<String, byte[]> e : files.entrySet()) {
                h.addAttachment(e.getKey(), new ByteArrayResource(e.getValue()));
            }
            s.send(m);
            return true;
        } catch (Exception e) {
            log.error("Could not send e-mail to {}: {}", to, e.getMessage());
            return false;
        }
    }
}
