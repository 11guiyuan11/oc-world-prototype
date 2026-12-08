package com.ocreate.config;

import com.ocreate.websocket.MapSocketHandler;
import com.ocreate.websocket.RelationLayoutSocketHandler;
import com.ocreate.websocket.TimelineSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final RelationLayoutSocketHandler relationLayoutSocketHandler;
    private final MapSocketHandler mapSocketHandler;
    private final TimelineSocketHandler timelineSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(relationLayoutSocketHandler, "/ws/relation-layout")
                .setAllowedOriginPatterns("*");
        registry.addHandler(mapSocketHandler, "/ws/map")
                .setAllowedOriginPatterns("*");
        registry.addHandler(timelineSocketHandler, "/ws/timeline")
                .setAllowedOriginPatterns("*");
    }
}
