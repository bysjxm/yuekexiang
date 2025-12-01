package com.yue.bksbrwsle.annotation;

import com.yue.bksbrwsle.common.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限控制切面，检查用户是否有权限访问接口
 */
@Aspect
@Component
public class PermissionAspect {

    @Around("@annotation(com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return Result.unauthorized("无法获取请求信息");
        }

        HttpServletRequest request = attributes.getRequest();

        // 2. 从请求属性中获取用户角色（由AuthInterceptor设置）
        Integer currentUserRole = (Integer) request.getAttribute("currentUserRole");
        if (currentUserRole == null) {
            return Result.unauthorized("用户未登录或登录已过期");
        }

        // 3. 获取方法上的权限注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        YueKeXiangRequirePermission permission = method.getAnnotation(YueKeXiangRequirePermission.class);

        if (permission == null) {
            // 如果没有权限注解，直接放行
            return joinPoint.proceed();
        }

        // 4. 权限校验
        if (!hasPermission(currentUserRole, permission)) {
            return Result.forbidden("无权限访问该接口");
        }

        // 5. 权限通过，执行原方法
        return joinPoint.proceed();
    }

    /**
     * 检查用户是否有权限
     */
    private boolean hasPermission(Integer userRole, YueKeXiangRequirePermission permission) {
        // 快捷方式检查
        if (permission.adminOnly() && userRole != 1) {
            return false;
        }
        if (permission.userOnly() && userRole != 0) {
            return false;
        }

        // 角色数组检查
        int[] requiredRoles = permission.roles();
        return Arrays.stream(requiredRoles).anyMatch(role -> role == userRole);
    }
}