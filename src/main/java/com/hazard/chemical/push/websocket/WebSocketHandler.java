package com.hazard.chemical.push.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        URI uri = session.getUri();
        if (uri != null) {
            Map<String, String> queryParams = UriComponentsBuilder.fromUri(uri).build().getQueryParams().toSingleValueMap();
            String targetType = queryParams.get("targetType");
            String targetId = queryParams.get("targetId");
            String key;
            if ("EMERGENCY_CENTER".equals(targetType)) {
                key = "EMERGENCY_CENTER";
            } else {
                key = targetType + "_" + targetId;
            }
            sessions.put(key, session);
            log.info("WebSocket连接建立，key: {}", key);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
        log.info("WebSocket连接关闭");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    public static void sendMessageToTarget(String targetKey, String message) {
        WebSocketSession session = sessions.get(targetKey);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
                log.info("推送消息给目标 {} 成功", targetKey);
            } catch (IOException e) {
                log.error("推送消息给目标 {} 失败: {}", targetKey, e.getMessage());
            }
        } else {
            log.warn("目标 {} 未连接", targetKey);
        }
    }

    public static void broadcastMessage(String message) {
        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            WebSocketSession session = entry.getValue();
            if (session != null && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("广播消息给目标 {} 失败: {}", entry.getKey(), e.getMessage());
                }
            }
        }
        log.info("广播消息完成，目标数量: {}", sessions.size());
    }
}
