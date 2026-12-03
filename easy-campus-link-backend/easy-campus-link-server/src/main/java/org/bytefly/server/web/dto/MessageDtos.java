package org.bytefly.server.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class MessageDtos {

    private MessageDtos() {
    }

    public record MessageView(Long id, Long conversationId, Long senderId, Long receiverId,
                              String messageType, String content, LocalDateTime readAt,
                              LocalDateTime createdAt, List<String> imageUrls) {
    }
}
