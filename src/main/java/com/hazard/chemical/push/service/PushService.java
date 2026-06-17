package com.hazard.chemical.push.service;

import com.hazard.chemical.entity.PushMessage;
import com.hazard.chemical.entity.PushMessage.MessageType;
import com.hazard.chemical.entity.PushMessage.TargetType;
import com.hazard.chemical.push.websocket.WebSocketHandler;
import com.hazard.chemical.repository.PushMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushService {

    private final PushMessageRepository pushMessageRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void pushToEnterprise(Long enterpriseId, MessageType type, String title, String content, Long bizId) {
        PushMessage message = PushMessage.builder()
                .targetType(TargetType.ENTERPRISE)
                .targetId(enterpriseId)
                .messageType(type)
                .title(title)
                .content(content)
                .bizId(bizId)
                .hasRead(false)
                .build();
        pushMessageRepository.save(message);
        sendWebSocketMessage("ENTERPRISE_" + enterpriseId, message);
    }

    @Transactional
    public void pushToRegulator(Long regulatorId, MessageType type, String title, String content, Long bizId) {
        PushMessage message = PushMessage.builder()
                .targetType(TargetType.REGULATOR)
                .targetId(regulatorId)
                .messageType(type)
                .title(title)
                .content(content)
                .bizId(bizId)
                .hasRead(false)
                .build();
        pushMessageRepository.save(message);
        sendWebSocketMessage("REGULATOR_" + regulatorId, message);
    }

    @Transactional
    public void pushToEmergencyCenter(MessageType type, String title, String content, Long bizId) {
        PushMessage message = PushMessage.builder()
                .targetType(TargetType.EMERGENCY_CENTER)
                .targetId(null)
                .messageType(type)
                .title(title)
                .content(content)
                .bizId(bizId)
                .hasRead(false)
                .build();
        pushMessageRepository.save(message);
        sendWebSocketMessage("EMERGENCY_CENTER", message);
    }

    public List<PushMessage> listMessages(TargetType targetType, Long targetId) {
        return pushMessageRepository.findByTargetTypeAndTargetIdOrderByCreateTimeDesc(targetType, targetId);
    }

    @Transactional
    public void markAsRead(Long messageId) {
        pushMessageRepository.findById(messageId).ifPresent(message -> {
            message.setHasRead(true);
            pushMessageRepository.save(message);
        });
    }

    public Long getUnreadCount(TargetType targetType, Long targetId) {
        List<PushMessage> unreadMessages = pushMessageRepository.findByTargetTypeAndTargetIdAndHasRead(targetType, targetId, false);
        return (long) unreadMessages.size();
    }

    private void sendWebSocketMessage(String targetKey, PushMessage message) {
        try {
            Map<String, Object> msgMap = new HashMap<>();
            msgMap.put("id", message.getId());
            msgMap.put("targetType", message.getTargetType());
            msgMap.put("targetId", message.getTargetId());
            msgMap.put("messageType", message.getMessageType());
            msgMap.put("title", message.getTitle());
            msgMap.put("content", message.getContent());
            msgMap.put("bizId", message.getBizId());
            msgMap.put("hasRead", message.getHasRead());
            msgMap.put("createTime", message.getCreateTime());
            String json = objectMapper.writeValueAsString(msgMap);
            WebSocketHandler.sendMessageToTarget(targetKey, json);
        } catch (Exception e) {
            log.error("WebSocket推送消息失败: {}", e.getMessage());
        }
    }
}
