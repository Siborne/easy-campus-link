package org.bytefly.server.ws;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.redis.pubsub-enabled", havingValue = "true", matchIfMissing = true)
public class ChatRedisSubscriber {

    private final ChatWebSocketHandler handler;

    @Bean
    public RedisMessageListenerContainer chatListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener((message, pattern) -> {
            String body = new String(message.getBody());
            int separator = body.indexOf('|');
            if (separator > 0) {
                try {
                    Long userId = Long.valueOf(body.substring(0, separator));
                    handler.pushLocal(userId, body.substring(separator + 1));
                } catch (NumberFormatException exception) {
                    log.warn("Invalid chat push message: {}", body);
                }
            }
        }, new ChannelTopic(ChatMessageBroadcaster.CHANNEL));
        return container;
    }
}
