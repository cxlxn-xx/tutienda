package ar.com.tienda.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.mail.from:no-reply@tutienda.com}")
    private String from;

    public EmailService(ObjectProvider<JavaMailSender> provider) {
        this.mailSender = provider.getIfAvailable();
    }

    public void send(String to, String subject, String htmlBody) {
        if (!enabled || mailSender == null) {
            log.info("""

                    ┌──────────────────────────────────────────────────────────────
                    │ 📧 EMAIL (simulado — MAIL_ENABLED=false)
                    │ Para: {}
                    │ Asunto: {}
                    │ {}
                    └──────────────────────────────────────────────────────────────
                    """, to, subject, htmlBody);
            return;
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(to);
            h.setSubject(subject);
            h.setText(htmlBody, true);
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Error enviando email a {}: {}", to, e.getMessage());
        }
    }
}