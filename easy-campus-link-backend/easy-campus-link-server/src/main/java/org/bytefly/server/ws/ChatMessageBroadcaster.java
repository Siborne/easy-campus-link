package org.bytefly.server.ws;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatMessageBroadcaster {

    public static final String CHANNEL = "campus:chat:push";

    private final StringRedisTemplate redisTemplate;

    public void broadcast(Long userId, String payload) {
        try {
            redisTemplate.convertAndSend(CHANNEL, userId + "|" + payload);
        } catch (RuntimeException exception) {
            log.warn("Redis chat broadcast failed for user {}", userId, exception);
        }
    }
}
