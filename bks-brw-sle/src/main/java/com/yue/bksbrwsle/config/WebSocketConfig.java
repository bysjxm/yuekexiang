package com.yue.bksbrwsle.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket配置类
 */
@Configuration // 声明当前类是一个配置类
@EnableWebSocket // 启用WebSocket支持
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private ServiceWebSocketHandler serviceWebSocketHandler; // 注入自定义WebSocketHandler，用于处理WebSocket消息

    @Autowired
    private ServiceWebSocketInterceptor serviceWebSocketInterceptor; // 注入自定义WebSocketInterceptor，用于拦截WebSocket握手请求

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) { // 注册WebSocketHandler，并设置允许跨域访问
        registry.addHandler(serviceWebSocketHandler, "/ws/service")
                .setAllowedOriginPatterns("*")
                .addInterceptors(serviceWebSocketInterceptor);
    }
}