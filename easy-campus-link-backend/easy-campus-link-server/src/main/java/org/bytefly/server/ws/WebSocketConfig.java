package org.bytefly.server.ws;

import lombok.RequiredArgsConstructor;
import org.bytefly.security.JwtService;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;

import java.util.Map;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatWebSocketHandler chatWebSocketHandler;
    private final JwtService jwtService;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatWebSocketHandler, "/ws/chat")
                .setAllowedOriginPatterns("*")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
                        String token = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                        if (token == null) {
                            String query = request.getURI().getQuery();
                            if (query != null && query.startsWith("token=")) {
                                token = java.net.URLDecoder.decode(query.substring(6),
                                        java.nio.charset.StandardCharsets.UTF_8);
                            } else {
                                token = query;
                            }
                        }
                        if (token != null && token.startsWith("Bearer ")) {
                            token = token.substring(7);
                        }
                        try {
                            attributes.put("userId", Long.valueOf(jwtService.parse(token).getSubject()));
                            return true;
                        } catch (Exception exception) {
                            return false;
                        }
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                               WebSocketHandler wsHandler, Exception exception) {
                    }
                });
    }
}
