package org.bytefly.server.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytefly.core.domain.entity.NotificationOutbox;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationSender {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.notification.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.notification.email.from:no-reply@easy-campus-link.local}")
    private String from;

    public void send(NotificationOutbox outbox, Map<String, Object> payload) {
        String channel = outbox.getChannel();
        if ("IN_APP".equals(channel)) {
            return;
        }
        if ("EMAIL".equals(channel)) {
            sendEmail(outbox, payload);
            return;
        }
        if ("SMS".equals(channel)) {
            sendSms(outbox, payload);
            return;
        }
        throw new IllegalStateException("不支持的通知渠道: " + channel);
    }

    private void sendEmail(NotificationOutbox outbox, Map<String, Object> payload) {
        if (!emailEnabled) {
            log.info("Email notification suppressed: id={} to={} title={}",
                    outbox.getId(), payload.get("to"), payload.get("title"));
            return;
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("邮件发送器未配置");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(String.valueOf(payload.get("to")));
        message.setSubject(String.valueOf(payload.get("title")));
        message.setText(String.valueOf(payload.get("content")));
        mailSender.send(message);
    }

    private void sendSms(NotificationOutbox outbox, Map<String, Object> payload) {
        log.info("SMS notification queued for provider integration: id={} to={} title={}",
                outbox.getId(), payload.get("to"), payload.get("title"));
    }
}
