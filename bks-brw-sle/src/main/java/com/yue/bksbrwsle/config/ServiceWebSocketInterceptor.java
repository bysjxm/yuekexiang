package com.yue.bksbrwsle.config;

import com.yue.bksbrwsle.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket握手拦截器 - 用于Token验证
 */
@Component
public class ServiceWebSocketInterceptor implements HandshakeInterceptor {

    @Autowired
    private JwtUtils jwtUtils; // 用于Token验证

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, 
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        
        // 从请求参数中获取Token
        String query = request.getURI().getQuery();
        if (query != null && query.contains("token=")) {
            String token = query.substring(query.indexOf("token=") + 6);
            // 处理可能的其他参数
            if (token.contains("&")) {
                token = token.substring(0, token.indexOf("&"));
            }
            
            try {
                // 验证Token
                jwtUtils.validateToken(token);
                
                // 从Token中提取用户信息
                Long userId = jwtUtils.getUserIdFromToken(token);
                String username = jwtUtils.getUsernameFromToken(token);
                Integer role = jwtUtils.getRoleFromToken(token);
                
                // 将用户信息存入WebSocket Session属性
                attributes.put("userId", userId);
                attributes.put("username", username);
                attributes.put("role", role);
                attributes.put("token", token);
                
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, 
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手成功后调用
    }
}