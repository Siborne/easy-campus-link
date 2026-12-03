package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytefly.core.domain.entity.NotificationOutbox;
import org.bytefly.core.mapper.NotificationOutboxMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationOutboxService {

    private final NotificationOutboxMapper outboxMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public void enqueue(Long userId, String channel, String templateCode, Map<String, Object> payload) {
        NotificationOutbox outbox = new NotificationOutbox();
        outbox.setUserId(userId);
        outbox.setChannel(channel);
        outbox.setTemplateCode(templateCode);
        try {
            outbox.setPayload(objectMapper.writeValueAsString(payload == null ? Map.of() : payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("通知内容序列化失败", exception);
        }
        outbox.setStatus("PENDING");
        outbox.setAttempts(0);
        outbox.setNextAttemptAt(LocalDateTime.now());
        outbox.setCreatedAt(LocalDateTime.now());
        outboxMapper.insert(outbox);
    }

    public List<NotificationOutbox> pending(int limit) {
        return outboxMapper.selectList(new LambdaQueryWrapper<NotificationOutbox>()
                .eq(NotificationOutbox::getStatus, "PENDING")
                .le(NotificationOutbox::getNextAttemptAt, LocalDateTime.now())
                .orderByAsc(NotificationOutbox::getId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 200))));
    }

    @Transactional
    public void markSent(Long id) {
        NotificationOutbox outbox = outboxMapper.selectById(id);
        if (outbox == null) {
            return;
        }
        outbox.setStatus("SENT");
        outbox.setSentAt(LocalDateTime.now());
        outbox.setLastError(null);
        outboxMapper.updateById(outbox);
    }

    @Transactional
    public void markFailed(Long id, String error) {
        NotificationOutbox outbox = outboxMapper.selectById(id);
        if (outbox == null) {
            return;
        }
        int attempts = (outbox.getAttempts() == null ? 0 : outbox.getAttempts()) + 1;
        outbox.setAttempts(attempts);
        outbox.setLastError(error == null ? "unknown" : error.substring(0, Math.min(error.length(), 900)));
        outbox.setStatus(attempts >= 5 ? "FAILED" : "PENDING");
        outbox.setNextAttemptAt(LocalDateTime.now().plusMinutes(Math.min(60, 1L << attempts)));
        outboxMapper.updateById(outbox);
    }

    public Map<String, Object> payload(NotificationOutbox outbox) {
        try {
            return objectMapper.readValue(outbox.getPayload(), LinkedHashMap.class);
        } catch (JsonProcessingException exception) {
            log.warn("Invalid outbox payload {}", outbox.getId());
            return Map.of();
        }
    }
}
