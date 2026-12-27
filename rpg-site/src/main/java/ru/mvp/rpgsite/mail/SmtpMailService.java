package ru.mvp.rpgsite.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;

@Service
public class SmtpMailService {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailService.class);

    private final JavaMailSender mailSender;
    private final AppProperties properties;
    private final String mailUsername;
    private final String mailPassword;

    public SmtpMailService(
            JavaMailSender mailSender,
            AppProperties properties,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword
    ) {
        this.mailSender = mailSender;
        this.properties = properties;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    public void send(String to, String subject, String body) {
        if (mailUsername == null || mailUsername.isBlank() || mailPassword == null || mailPassword.isBlank()) {
            throw new BusinessException("Почтовый сервер не настроен. Укажите MAIL_USERNAME и MAIL_PASSWORD для Mail.ru.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.getMailFrom());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            mailSender.send(message);
            log.info("Письмо отправлено на {}", to);
        } catch (MailException ex) {
            log.error("Не удалось отправить письмо на {}", to, ex);
            throw new BusinessException("Не удалось отправить письмо на " + to + ". Проверьте адрес и доступ к почте Mail.ru.");
        }
    }
}
