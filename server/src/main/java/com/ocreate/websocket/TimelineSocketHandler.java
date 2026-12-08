package com.ocreate.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.util.JwtUtil;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.World;
import com.ocreate.entity.WorkspaceMember;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.mapper.WorkspaceMemberMapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimelineSocketHandler extends TextWebSocketHandler {

    private final JwtUtil jwtUtil;
    private final SysUserMapper userMapper;
    private final WorldMapper worldMapper;
    private final WorkspaceMemberMapper memberMapper;
    private final ObjectMapper objectMapper;

    private final Map<Long, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = queryParam(session, "token");
        String worldIdText = queryParam(session, "worldId");
        if (token == null || worldIdText == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("missing credentials"));
            return;
        }
        Long userId;
        Long worldId;
        try {
            worldId = Long.valueOf(worldIdText);
            Claims claims = jwtUtil.parse(token);
            userId = jwtUtil.getUserId(claims);
            SysUser user = userMapper.selectById(userId);
            if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
                session.close(CloseStatus.NOT_ACCEPTABLE.withReason("disabled"));
                return;
            }
            int currentVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
            if (jwtUtil.getTokenVersion(claims) != currentVersion) {
                session.close(CloseStatus.NOT_ACCEPTABLE.withReason("token expired"));
                return;
            }
        } catch (Exception e) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("invalid token"));
            return;
        }

        World world = worldMapper.selectById(worldId);
        if (world == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("world not found"));
            return;
        }
        WorkspaceMember member = memberMapper.selectOne(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<WorkspaceMember>lambdaQuery()
                        .eq(WorkspaceMember::getWorkspaceId, world.getWorkspaceId())
                        .eq(WorkspaceMember::getUserId, userId)
                        .last("LIMIT 1"));
        if (member == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("forbidden"));
            return;
        }

        session.getAttributes().put("worldId", worldId);
        session.getAttributes().put("userId", userId);
        sessions.computeIfAbsent(worldId, key -> ConcurrentHashMap.newKeySet()).add(session);
        session.sendMessage(new TextMessage("{\"type\":\"connected\"}"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object worldId = session.getAttributes().get("worldId");
        if (worldId instanceof Long id) {
            Set<WebSocketSession> set = sessions.get(id);
            if (set != null) {
                set.remove(session);
                if (set.isEmpty()) {
                    sessions.remove(id);
                }
            }
        }
    }

    public void broadcast(Long worldId, Long eventId, String changeType, Long updatedBy) {
        Set<WebSocketSession> set = sessions.get(worldId);
        if (set == null || set.isEmpty()) {
            return;
        }
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "type", "timeline-changed",
                    "worldId", worldId,
                    "eventId", eventId == null ? 0 : eventId,
                    "changeType", changeType,
                    "updatedBy", updatedBy
            ));
            for (WebSocketSession session : set) {
                if (!session.isOpen()) {
                    set.remove(session);
                    continue;
                }
                Object userId = session.getAttributes().get("userId");
                if (userId instanceof Long uid && uid.equals(updatedBy)) {
                    continue;
                }
                try {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(payload));
                    }
                } catch (Exception e) {
                    log.debug("send timeline update failed", e);
                }
            }
        } catch (Exception e) {
            log.warn("serialize timeline update failed", e);
        }
    }

    private String queryParam(WebSocketSession session, String name) {
        if (session.getUri() == null) {
            return null;
        }
        return UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams().getFirst(name);
    }
}
