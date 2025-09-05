package net.qrxa.framework.config.email.handler;

import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.model.enums.SendResetCodeAction;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.util.StreamUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.annotation.PostConstruct;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.util.Base64;
import java.util.Date;

/**
 * 邮件服务实现类
 */
@Slf4j
public class EmailSender {

    private JavaMailSender mailSender;
    private TemplateEngine templateEngine;
    private String from;
    public EmailSender(JavaMailSender mailSender,
                       TemplateEngine templateEngine,
                       String from) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.from = from;
    }


    private String logoBase64;

    /**
     * 初始化logo的base64编码
     */
    @PostConstruct
    public void init() {
        try {
            // 从classpath加载logo图片
            ClassPathResource resource = new ClassPathResource("static/images/logo.png");
            byte[] bytes = StreamUtils.copyToByteArray(resource.getInputStream());
            // 转换为base64
            logoBase64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            log.error("加载logo图片失败", e);
            // 使用默认的文字logo
            logoBase64 = null;
        }
    }

    public boolean sendVerificationCode(String to, String code) {
        try {
            doSendVerificationCode(to, code, null);
            return true;
        } catch (Exception e) {
            log.error("发送验证码邮件失败: to={}, code={}", to, code, e);
            return false;
        }
    }

    @Async
    public void sendVerificationCodeAsync(String to, String code) {
        try {
            sendVerificationCodeSync(to, code, null);
            log.info("异步发送验证码邮件成功: to={}", to);
        } catch (Exception e) {
            log.error("异步发送验证码邮件失败: to={}, code={}", to, code, e);
            // 异步方法中记录错误但不再抛出异常，因为异步无法直接返回给用户
        }
    }

    @Async
    public void sendVerificationCodeAsync(String to, String code, SendResetCodeAction action) {
        try {
            sendVerificationCodeSync(to, code, action);
            log.info("异步发送{}验证码邮件成功: to={}", action.getDesc(), to);
        } catch (Exception e) {
            log.error("异步发送{}验证码邮件失败: to={}, code={}", action.getDesc(), to, code, e);
            // 异步方法中记录错误但不再抛出异常，因为异步无法直接返回给用户
        }
    }

    /**
     * 同步发送验证码邮件
     *
     * @param to 收件人邮箱
     * @param code 验证码
     * @param action 发送动作类型
     * @throws ServiceException 如果邮件发送失败
     */
    public void sendVerificationCodeSync(String to, String code, SendResetCodeAction action) {
        // 提前获取操作描述，避免重复定义
        String actionDesc = action != null ? action.getDesc() + "验证码" : "验证码";

        try {
            // 执行邮件发送
            doSendVerificationCode(to, code, action);

        } catch (Exception e) {
            // 记录失败日志
            log.error("发送{}邮件失败: to={}, code={}, 原因: {}", actionDesc, to, code, e.getMessage(), e);

            // 检查特定异常类型并转换为业务异常
            checkAndThrowEmailNotExistException(e);

            // 其他类型异常统一包装为业务异常
            throw new ServiceException("发送" + actionDesc + "邮件失败", e);
        }
    }

    public boolean sendSimpleMail(String to, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            // 设置发件人
            message.setFrom(from);
            // 设置收件人
            message.setTo(to);
            // 设置主题
            message.setSubject(subject);
            // 设置内容
            message.setText(content);
            // 设置发送时间
            message.setSentDate(new Date());

            // 发送邮件
            mailSender.send(message);
            log.info("发送简单邮件成功: to={}, subject={}", to, subject);
            return true;
        } catch (Exception e) {
            log.error("发送简单邮件失败: to={}, subject={}", to, subject, e);
            return false;
        }
    }

    public boolean sendHtmlMail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            // 设置发件人
            helper.setFrom(from);
            // 设置收件人
            helper.setTo(to);
            // 设置主题
            helper.setSubject(subject);
            // 设置HTML内容
            helper.setText(content, true);
            // 设置发送时间
            helper.setSentDate(new Date());

            // 发送邮件
            mailSender.send(message);
            log.info("发送HTML邮件成功: to={}, subject={}", to, subject);
            return true;
        } catch (Exception e) {
            log.error("发送HTML邮件失败: to={}, subject={}", to, subject, e);
            return false;
        }
    }

    /**
     * 执行发送验证码邮件
     */
    private void doSendVerificationCode(String to, String code, SendResetCodeAction action) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        // 设置发件人
        helper.setFrom(from);
        // 设置收件人
        helper.setTo(to);
        // 设置发送时间
        helper.setSentDate(new Date());

        // 准备模板上下文
        Context context = new Context();

        // 设置Logo
        context.setVariable("logo", logoBase64);

        // 根据不同类型设置不同的标题和内容
        if (action != null) {
            switch (action) {
                case REGISTER:
                    context.setVariable("title", "注册验证");
                    context.setVariable("subtitle", "欢迎注册TCM系统");
                    context.setVariable("message", "您正在注册TCM系统账号，请使用以下验证码完成注册：");
                    helper.setSubject("注册验证");
                    break;
                case RESET_PASSWORD:
                    context.setVariable("title", "重置密码");
                    context.setVariable("subtitle", "密码重置验证");
                    context.setVariable("message", "您正在进行重置密码操作，请使用以下验证码完成重置：");
                    helper.setSubject("重置密码");
                    break;
                case LOGIN:
                    context.setVariable("title", "登录验证");
                    context.setVariable("subtitle", "安全登录验证");
                    context.setVariable("message", "您正在登录TCM系统，请使用以下验证码完成登录：");
                    helper.setSubject("登录验证");
                    break;
                default:
                    context.setVariable("title", "验证码");
                    context.setVariable("subtitle", "身份验证");
                    context.setVariable("message", "您正在进行身份验证，请使用以下验证码完成验证：");
                    helper.setSubject("验证码");
            }
        } else {
            context.setVariable("title", "验证码");
            context.setVariable("subtitle", "身份验证");
            context.setVariable("message", "您正在进行身份验证，请使用以下验证码完成验证：");
            helper.setSubject("验证码");
        }

        // 设置验证码和过期时间
        context.setVariable("code", code);
        context.setVariable("expireMinutes", 5);

        // 使用模板生成内容
        String content = templateEngine.process("mail/verification-code", context);
        // 设置邮件内容
        helper.setText(content, true);

        // 发送邮件
        mailSender.send(message);
        log.info("发送{}邮件成功: to={}, code={}", action.getDesc() + "验证码", to, code);
    }

    /**
     * 检查异常是否为邮箱不存在错误，如果是则抛出对应的业务异常
     *
     * @param e 原始异常
     */
    private void checkAndThrowEmailNotExistException(Exception e) {
        if (e instanceof org.springframework.mail.MailSendException) {
            String errorMsg = e.getMessage();
            // 检查是否包含特定的SMTP错误信息
            if (errorMsg != null && (
                errorMsg.contains("non-existent account") ||
                errorMsg.contains("550") && errorMsg.contains("recipient") ||
                errorMsg.contains("550") && errorMsg.contains("mailbox")
            )) {
                throw new ServiceException(ErrorCode.EMAIL_NOT_EXIST.code(), ErrorCode.EMAIL_NOT_EXIST.desc(), e);
            }
        }
    }
}