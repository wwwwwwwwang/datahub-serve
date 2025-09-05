package net.qrxa.framework.config.email;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.config.email.handler.EmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;

/**
 * 邮件配置类
 */
@Configuration
@RequiredArgsConstructor
public class EmailAutoConfiguration {
    
    @Value("${spring.mail.username}")
    private String username;

    @Value("${qrxa.email.from}")
    private String from;

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    /**
     * 配置邮件服务
     */
    @Bean
    public EmailSender emailService() {
        from = String.format("%s <%s>", from, username);
        return new EmailSender(mailSender,templateEngine,from);
    }
}