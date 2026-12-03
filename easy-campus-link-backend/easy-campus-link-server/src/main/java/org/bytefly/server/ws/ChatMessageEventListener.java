package org.bytefly.server.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.core.service.MessageSentEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ChatMessageEventListener {

    private final ChatMessageBroadcaster broadcaster;
    private final ObjectMapper objectMapper;

    @EventListener
    public void onMessageSent(MessageSentEvent event) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("type", "MESSAGE");
            payload.put("message", event.message());
            broadcaster.broadcast(event.message().getReceiverId(), objectMapper.writeValueAsString(payload));
        } catch (Exception ignored) {
        }
    }
}
