package com.yue.bksbrwsle.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.util.JwtUtils;
import com.yue.bksbrwsle.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 通用认证拦截器，验证用户登录状态
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setContentType("application/json;charset=UTF-8");

        // 1. 获取请求Token（从Authorization头中提取，格式：Bearer Token）
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // 无Token时直接返回未登录
            Result result = Result.unauthorized("请先登录（未获取到有效Token）");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }

        // 2. 提取Token并校验黑名单（防止已注销/过期的Token被复用）
        String token = authHeader.substring(7);
        if (redisUtils.isInBlacklist(token)) {
            Result result = Result.unauthorized("Token已失效，请重新登录");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }

        // 3. 验证Token有效性并存储用户信息到请求属性
        try {
            jwtUtils.validateToken(token);
            // 从Token中提取用户关联的关键信息
            String username = jwtUtils.getUsernameFromToken(token);
            Long userId = jwtUtils.getUserIdFromToken(token);
            Integer role = jwtUtils.getRoleFromToken(token); // 获取角色

            // 将用户信息存入request
            request.setAttribute("currentUsername", username);
            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUserRole", role); // 存储角色
            return true;
        } catch (RuntimeException e) {
            // Token验证失败（过期、篡改等），返回未登录
            Result result = Result.unauthorized(e.getMessage());
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }
    }
}