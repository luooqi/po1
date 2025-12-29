package org.example.zufangzi.handler;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.zufangzi.model.Message;
import org.example.zufangzi.model.User;
import org.example.zufangzi.service.MessageService;
import org.example.zufangzi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.put(userId, session);
            System.out.println("WebSocket: 用户 " + userId + " 已连接. SessionID=" + session.getId());
        } else {
            System.out.println("WebSocket: 未认证连接 " + session.getId());
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("WebSocket: 传输错误 - " + exception.getMessage());
        exception.printStackTrace();
        super.handleTransportError(session, exception);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println("WebSocket: 收到消息 - " + payload);
        
        try {
            JsonNode json = objectMapper.readTree(payload);
            Long senderId = (Long) session.getAttributes().get("userId");
            
            long receiverId = json.path("receiverId").asLong(0);
            if (receiverId == 0) {
                System.err.println("WebSocket: 无效的接收者ID");
                return;
            }
            
            Long houseId = json.has("houseId") && !json.get("houseId").isNull() ? json.get("houseId").asLong() : null;
            String content = json.path("content").asText();
            
            if (content == null || content.trim().isEmpty()) {
                System.err.println("WebSocket: 内容为空");
                return;
            }

            System.out.println("WebSocket: 处理中 - Sender=" + senderId + ", Receiver=" + receiverId + ", House=" + houseId);
            
            Message savedMessage = messageService.saveMessage(senderId, receiverId, houseId, content);
            System.out.println("WebSocket: 消息已保存 ID=" + savedMessage.getId());

            // 发送给接收者
            WebSocketSession receiverSession = userSessions.get(receiverId);
            if (receiverSession != null && receiverSession.isOpen()) {
                Map<String, Object> response = new HashMap<>();
                response.put("type", "chat");
                response.put("message", savedMessage);
                receiverSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
                System.out.println("WebSocket: 已转发给接收者 " + receiverId);
            }
            
            // 确认回执给发送者（可选，用于更新ID等）
            // ...

        } catch (Exception e) {
            System.err.println("WebSocket: 处理异常 - " + e.getMessage());
            e.printStackTrace();
            sendMessageToSession(session, createErrorMessage("系统错误: " + e.getMessage()));
        }
    }

    private void sendMessageToSession(WebSocketSession session, TextMessage message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(message);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private TextMessage createErrorMessage(String error) {
        Map<String, String> map = new HashMap<>();
        map.put("error", error);
        try {
            return new TextMessage(objectMapper.writeValueAsString(map));
        } catch (Exception e) {
            return new TextMessage("{\"error\":\"" + error + "\"}");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            userSessions.remove(userId);
            System.out.println("WebSocket: 用户 " + userId + " 已断开连接");
        }
    }
}
