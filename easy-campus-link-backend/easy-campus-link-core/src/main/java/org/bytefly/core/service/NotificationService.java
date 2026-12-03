package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.core.domain.entity.Notification;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.NotificationMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationOutboxService outboxService;
    private final AppUserMapper userMapper;

    public void send(Long userId, String type, String title, String content,
                     String businessType, Long businessId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBusinessType(businessType);
        notification.setBusinessId(businessId);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setDeleted(false);
        notificationMapper.insert(notification);
        outboxService.enqueue(userId, "IN_APP", type,
                java.util.Map.of("title", title, "content", content,
                        "businessType", businessType == null ? "" : businessType,
                        "businessId", businessId == null ? 0 : businessId));
        AppUser user = userMapper.selectById(userId);
        if (user != null && user.getEmail() != null && !user.getEmail().isBlank()) {
            outboxService.enqueue(userId, "EMAIL", type,
                    java.util.Map.of("to", user.getEmail(), "title", title,
                            "content", content, "businessType", businessType == null ? "" : businessType,
                            "businessId", businessId == null ? 0 : businessId));
        }
        if (user != null && user.getPhone() != null && !user.getPhone().isBlank()) {
            outboxService.enqueue(userId, "SMS", type,
                    java.util.Map.of("to", user.getPhone(), "title", title,
                            "content", content, "businessType", businessType == null ? "" : businessType,
                            "businessId", businessId == null ? 0 : businessId));
        }
    }
}
