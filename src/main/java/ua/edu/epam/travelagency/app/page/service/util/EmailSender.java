package ua.edu.epam.travelagency.app.page.service.util;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSender {

    private final JavaMailSender mailSender;
    private final org.thymeleaf.TemplateEngine templateEngine;

    @Value("${emails.sender_email}")
    private String senderEmail;

    public void sendAnswerEmail(String recipientEmail, String question, String answer, String answeredBy) {
        try {

            org.thymeleaf.context.Context context = new org.thymeleaf.context.Context();
            context.setVariable("question", question);
            context.setVariable("answer", answer);
            context.setVariable("answeredBy", answeredBy);

            String htmlContent = templateEngine.process("admin/faq/email-answer", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipientEmail);

            helper.setFrom("Travel Agency Support <" + senderEmail + ">");
            helper.setSubject("Answer from Travel Agency Support by: " + answeredBy);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Answer email sent successfully to: {}", recipientEmail);
        } catch (MessagingException e) {
            log.error("Failed to send answer email to {}", recipientEmail, e);
        }
    }
}