package com.yue.bksbrwsle.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客服WebSocket处理器 - 管理实时聊天连接
 */
@Slf4j
@Component
public class ServiceWebSocketHandler implements WebSocketHandler {

    // 存储用户WebSocket会话：key=用户ID, value=WebSocketSession
    private static final ConcurrentHashMap<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    // 存储管理员WebSocket会话：key=管理员ID, value=WebSocketSession
    private static final ConcurrentHashMap<Long, WebSocketSession> adminSessions = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper;

    @Autowired
    public ServiceWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        Integer role = (Integer) session.getAttributes().get("role");

        if (userId != null) {
            if (role == 1) { // 管理员
                adminSessions.put(userId, session);
                log.info("管理员 {} 连接WebSocket成功，当前在线管理员数：{}", userId, adminSessions.size());

                // 通知管理员有新的连接
                sendSystemMessageToAdmin(userId, "系统", "WebSocket连接已建立");
            } else { // 普通用户
                userSessions.put(userId, session);
                log.info("用户 {} 连接WebSocket成功，当前在线用户数：{}", userId, userSessions.size());

                // 欢迎消息
                sendSystemMessageToUser(userId, "客服系统", "欢迎使用在线客服，请选择客服进行咨询！");
            }

            // 更新在线用户/管理员列表
            sendOnlineStatusToAll();
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        Integer role = (Integer) session.getAttributes().get("role");
        String username = (String) session.getAttributes().get("username");

        if (userId == null) {
            return;
        }

        String payload = message.getPayload().toString();
        log.info("收到WebSocket消息 - 用户: {}, 角色: {}, 内容: {}", userId, role, payload);

        try {
            // 解析消息
            ChatMessage chatMessage = objectMapper.readValue(payload, ChatMessage.class);
            chatMessage.setSenderId(userId);
            chatMessage.setSenderName(username);
            chatMessage.setSenderRole(role);

            // 处理不同类型的消息
            handleChatMessage(chatMessage, session);

        } catch (Exception e) {
            log.error("处理WebSocket消息失败: {}", e.getMessage());
            sendErrorMessage(session, "消息格式错误");
        }
    }

    private void handleChatMessage(ChatMessage message, WebSocketSession session) throws IOException {
        switch (message.getType()) {
            case "user_message": // 用户发送消息给指定客服
                handleUserMessage(message);
                break;
            case "admin_message": // 管理员发送消息给指定用户
                handleAdminMessage(message);
                break;
            case "typing": // 输入状态
                handleTypingStatus(message);
                break;
            case "start_chat": // 开始聊天
                handleStartChat(message);
                break;
            default:
                sendErrorMessage(session, "不支持的消息类型");
        }
    }

    private void handleUserMessage(ChatMessage message) throws IOException {
        Long targetAdminId = message.getTargetAdminId();
        if (targetAdminId != null) {
            // 发送给指定管理员
            sendToAdmin(targetAdminId, message);

            // 确认消息已发送给用户
            message.setType("message_sent");
            sendToUser(message.getSenderId(), message);

            log.info("用户 {} 发送消息给管理员 {}", message.getSenderId(), targetAdminId);
        } else {
            // 如果没有指定管理员，发送给第一个在线管理员（兼容旧逻辑）
            if (!adminSessions.isEmpty()) {
                Long firstAdminId = adminSessions.keys().nextElement();
                message.setTargetAdminId(firstAdminId);
                sendToAdmin(firstAdminId, message);

                message.setType("message_sent");
                sendToUser(message.getSenderId(), message);

                log.info("用户 {} 发送消息，自动分配给管理员 {}", message.getSenderId(), firstAdminId);
            } else {
                sendErrorMessage(userSessions.get(message.getSenderId()), "暂无客服在线，请稍后重试");
            }
        }
    }

    private void handleAdminMessage(ChatMessage message) throws IOException {
        Long targetUserId = message.getTargetUserId();
        if (targetUserId != null) {
            // 发送给指定用户
            sendToUser(targetUserId, message);

            // 同时发送给管理员自己（确认发送）
            message.setType("message_sent");
            sendToAdmin(message.getSenderId(), message);

            log.info("管理员 {} 发送消息给用户 {}", message.getSenderId(), targetUserId);
        } else {
            sendErrorMessage(adminSessions.get(message.getSenderId()), "缺少目标用户ID");
        }
    }

    private void handleTypingStatus(ChatMessage message) throws IOException {
        message.setContent(message.isTyping() ? "正在输入..." : "");

        if (message.getSenderRole() == 1) { // 管理员输入状态
            if (message.getTargetUserId() != null) {
                sendToUser(message.getTargetUserId(), message);
            }
        } else { // 用户输入状态
            if (message.getTargetAdminId() != null) {
                sendToAdmin(message.getTargetAdminId(), message);
            }
        }
    }

    private void handleStartChat(ChatMessage message) throws IOException {
        // 用户开始与指定客服聊天
        Long targetAdminId = message.getTargetAdminId();
        if (targetAdminId != null) {
            // 通知指定客服有新用户开始聊天
            ChatMessage startMessage = new ChatMessage();
            startMessage.setType("user_start_chat");
            startMessage.setSenderId(message.getSenderId());
            startMessage.setSenderName(message.getSenderName());
            startMessage.setContent("用户开始咨询");
            startMessage.setTimestamp(System.currentTimeMillis());

            sendToAdmin(targetAdminId, startMessage);
            log.info("用户 {} 开始与管理员 {} 聊天", message.getSenderId(), targetAdminId);
        }
    }

    private void sendErrorMessage(WebSocketSession session, String errorMsg) throws IOException {
        ChatMessage errorMessage = new ChatMessage();
        errorMessage.setType("error");
        errorMessage.setContent(errorMsg);
        errorMessage.setTimestamp(System.currentTimeMillis());

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMessage)));
    }

    public void sendToUser(Long userId, ChatMessage message) throws IOException {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        }
    }

    public void sendToAdmin(Long adminId, ChatMessage message) throws IOException {
        WebSocketSession session = adminSessions.get(adminId);
        if (session != null && session.isOpen()) {
            String jsonMessage = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(jsonMessage));
        }
    }

    public void sendSystemMessageToUser(Long userId, String title, String content) throws IOException {
        ChatMessage systemMessage = new ChatMessage();
        systemMessage.setType("system");
        systemMessage.setSenderName(title);
        systemMessage.setContent(content);
        systemMessage.setTimestamp(System.currentTimeMillis());

        sendToUser(userId, systemMessage);
    }

    public void sendSystemMessageToAdmin(Long adminId, String title, String content) throws IOException {
        ChatMessage systemMessage = new ChatMessage();
        systemMessage.setType("system");
        systemMessage.setSenderName(title);
        systemMessage.setContent(content);
        systemMessage.setTimestamp(System.currentTimeMillis());

        sendToAdmin(adminId, systemMessage);
    }

    public void sendOnlineStatusToAll() throws IOException {
        // 通知所有管理员在线用户列表
        ChatMessage onlineUsersMessage = new ChatMessage();
        onlineUsersMessage.setType("online_users");
        onlineUsersMessage.setContent("当前在线用户: " + userSessions.size());
        onlineUsersMessage.setOnlineUsers(userSessions.keySet());
        onlineUsersMessage.setTimestamp(System.currentTimeMillis());

        for (Long adminId : adminSessions.keySet()) {
            sendToAdmin(adminId, onlineUsersMessage);
        }

        // 通知所有用户在线管理员列表
        ChatMessage onlineAdminsMessage = new ChatMessage();
        onlineAdminsMessage.setType("online_admins");
        onlineAdminsMessage.setContent("当前在线客服: " + adminSessions.size());
        onlineAdminsMessage.setOnlineAdmins(adminSessions.keySet());
        onlineAdminsMessage.setTimestamp(System.currentTimeMillis());

        for (Long userId : userSessions.keySet()) {
            sendToUser(userId, onlineAdminsMessage);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误: {}", exception.getMessage());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        Integer role = (Integer) session.getAttributes().get("role");

        if (userId != null) {
            if (role == 1) {
                adminSessions.remove(userId);
                log.info("管理员 {} 断开WebSocket连接，当前在线管理员数：{}", userId, adminSessions.size());
            } else {
                userSessions.remove(userId);
                log.info("用户 {} 断开WebSocket连接，当前在线用户数：{}", userId, userSessions.size());
            }

            // 更新在线状态
            sendOnlineStatusToAll();
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 获取在线管理员列表
     */
    public java.util.Set<Long> getOnlineAdmins() {
        return adminSessions.keySet();
    }

    /**
     * 获取在线用户列表
     */
    public java.util.Set<Long> getOnlineUsers() {
        return userSessions.keySet();
    }

    /**
     * 聊天消息实体类
     */
    public static class ChatMessage {
        private String type; // 消息类型：user_message, admin_message, system, typing, error, start_chat
        private Long senderId; // 发送者ID
        private String senderName; // 发送者名称
        private String senderAvatar; // 发送者头像
        private Integer senderRole; // 发送者角色：0-普通用户，1-管理员
        private Long targetUserId; // 目标用户ID
        private Long targetAdminId; // 目标管理员ID
        private String content; // 消息内容
        private Long timestamp; // 发送时间戳
        private Boolean typing; // 是否正在输入
        private java.util.Set<Long> onlineUsers; // 在线用户列表
        private java.util.Set<Long> onlineAdmins; // 在线客服列表

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public String getSenderName() { return senderName; }
        public void setSenderName(String senderName) { this.senderName = senderName; }
        public String getSenderAvatar() { return senderAvatar; }
        public void setSenderAvatar(String senderAvatar) { this.senderAvatar = senderAvatar; }
        public Integer getSenderRole() { return senderRole; }
        public void setSenderRole(Integer senderRole) { this.senderRole = senderRole; }
        public Long getTargetUserId() { return targetUserId; }
        public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
        public Long getTargetAdminId() { return targetAdminId; }
        public void setTargetAdminId(Long targetAdminId) { this.targetAdminId = targetAdminId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Long getTimestamp() { return timestamp; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
        public Boolean isTyping() { return typing; }
        public void setTyping(Boolean typing) { this.typing = typing; }
        public java.util.Set<Long> getOnlineUsers() { return onlineUsers; }
        public void setOnlineUsers(java.util.Set<Long> onlineUsers) { this.onlineUsers = onlineUsers; }
        public java.util.Set<Long> getOnlineAdmins() { return onlineAdmins; }
        public void setOnlineAdmins(java.util.Set<Long> onlineAdmins) { this.onlineAdmins = onlineAdmins; }
    }
}