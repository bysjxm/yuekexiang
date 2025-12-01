package com.yue.bksbrwsle.config;

import com.yue.bksbrwsle.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * 全局异常处理器- 统一处理Controller层和WebSocket异常
 * 提供更精细的异常处理和更友好的错误响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ==================== 业务异常处理 ====================

    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleBusinessException(BusinessException e, HttpServletRequest request) {
        logException("业务异常", request, e, false);
        return Result.error(e.getCode(), e.getMessage());
    }

    // ==================== 参数校验异常 ====================

    /**
     * 处理参数校验异常（@Validated注解触发）
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleValidationException(Exception e, HttpServletRequest request) {
        String errorMsg;
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            errorMsg = ex.getBindingResult().getFieldErrors().stream()
                    .map(fieldError -> fieldError.getField() + "：" + fieldError.getDefaultMessage())
                    .collect(Collectors.joining("；"));
        } else {
            BindException ex = (BindException) e;
            errorMsg = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("；"));
        }

        logException("参数校验失败", request, e, false);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理单参数校验异常（@RequestParam @PathVariable等参数校验）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        String errorMsg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("；"));

        logException("参数校验失败", request, e, false);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理缺少必要参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleMissingParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        String errorMsg = "缺少必要参数：" + e.getParameterName();
        logException("参数缺失", request, e, false);
        return Result.paramError(errorMsg);
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String errorMsg = String.format("参数'%s'类型不匹配，期望类型：%s",
                e.getName(), e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "未知");
        logException("参数类型错误", request, e, false);
        return Result.paramError(errorMsg);
    }

    // ==================== 数据操作异常 ====================

    /**
     * 处理唯一约束冲突异常
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result handleDuplicateKeyException(DuplicateKeyException e, HttpServletRequest request) {
        logException("数据唯一性冲突", request, e, true);
        return Result.error(HttpStatus.CONFLICT.value(), "数据已存在，请勿重复添加");
    }

    /**
     * 处理数据库约束异常
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException e, HttpServletRequest request) {
        logException("数据库约束冲突", request, e, true);

        // 根据不同的约束错误提供更友好的提示
        String errorMsg = e.getMessage();
        if (errorMsg.contains("foreign key constraint")) {
            return Result.error("存在关联数据，无法执行此操作");
        } else if (errorMsg.contains("Duplicate entry")) {
            return Result.error("数据已存在，请勿重复添加");
        } else {
            return Result.error("数据约束冲突，请检查数据完整性");
        }
    }

    /**
     * 处理数据库操作异常
     */
    @ExceptionHandler({DataAccessException.class, SQLException.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result handleDataAccessException(Exception e, HttpServletRequest request) {
        logException("数据库操作异常", request, e, true);

        if (isDevelopment()) {
            return Result.error("数据库操作失败：" + e.getMessage());
        } else {
            return Result.error("数据操作失败，请稍后重试");
        }
    }

    // ==================== 文件相关异常 ====================

    /**
     * 处理JSON解析异常
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        logException("JSON解析失败", request, e, false);

        String errorMsg = "请求参数格式错误";
        if (e.getMessage() != null && e.getMessage().contains("JSON")) {
            errorMsg = "请求参数JSON格式错误";
        }
        return Result.paramError(errorMsg);
    }

    /**
     * 处理文件大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e, HttpServletRequest request) {
        logException("文件上传大小超限", request, e, false);
        return Result.error("文件大小超过限制，请上传小于10MB的文件");
    }

    // ==================== 权限和访问异常 ====================

    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String currentUser = getCurrentUser(request);
        logger.warn("权限不足 - 时间: {} - URI: {} - 用户: {} - 错误: {}",
                LocalDateTime.now(), request.getRequestURI(), currentUser, e.getMessage());
        return Result.forbidden("权限不足，无法访问该资源");
    }

    /**
     * 处理权限校验异常
     */
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result handleSecurityException(SecurityException e, HttpServletRequest request) {
        String currentUser = getCurrentUser(request);
        logger.warn("权限校验失败 - 时间: {} - URI: {} - 用户: {} - 错误: {}",
                LocalDateTime.now(), request.getRequestURI(), currentUser, e.getMessage());
        return Result.forbidden(e.getMessage());
    }

    // ==================== HTTP相关异常 ====================

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        logger.warn("接口不存在 - 时间: {} - URI: {} - 方法: {}",
                LocalDateTime.now(), e.getRequestURL(), e.getHttpMethod());
        return Result.notFound("请求的接口不存在");
    }

    /**
     * 处理请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        logger.warn("请求方法不支持 - 时间: {} - URI: {} - 方法: {}",
                LocalDateTime.now(), request.getRequestURI(), request.getMethod());
        return Result.error(HttpStatus.METHOD_NOT_ALLOWED.value(), "请求方法不支持");
    }

    // ==================== 运行时异常 ====================

    /**
     * 处理已知的业务运行时异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        logException("参数异常", request, e, false);
        return Result.paramError(e.getMessage());
    }

    /**
     * 处理已知的业务运行时异常
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result handleIllegalStateException(IllegalStateException e, HttpServletRequest request) {
        logException("状态异常", request, e, true);
        return Result.error(e.getMessage());
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        logException("空指针异常", request, e, true);

        if (isDevelopment()) {
            return Result.error("系统异常：空指针错误 - " + e.getMessage());
        } else {
            return Result.error("系统异常，请联系管理员");
        }
    }

    /**
     * 处理其他运行时异常（兜底处理）
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        logException("运行时异常", request, e, true);

        if (isDevelopment()) {
            return Result.error("系统异常：" + e.getClass().getSimpleName() + " - " + e.getMessage());
        } else {
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    // ==================== 系统异常（最终兜底） ====================

    /**
     * 处理系统异常（最终兜底）
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result handleSystemException(Exception e, HttpServletRequest request) {
        logException("系统异常", request, e, true);

        if (isDevelopment()) {
            return Result.error("系统异常：" + e.getClass().getName() + " - " + e.getMessage());
        } else {
            return Result.error("系统繁忙，请稍后再试");
        }
    }

    // ==================== WebSocket异常处理 ====================

    /**
     * 处理WebSocket异常
     */
    @ExceptionHandler(WebSocketException.class)
    public Result handleWebSocketException(WebSocketException e) {
        logger.error("WebSocket异常 - 会话ID: {} - 错误: {}",
                e.getSessionId(), e.getMessage(), e);

        // 尝试向客户端发送错误消息
        if (e.getSession() != null && e.getSession().isOpen()) {
            try {
                Result errorResult = Result.error("WebSocket连接异常：" + e.getMessage());
                String errorJson = new com.fasterxml.jackson.databind.ObjectMapper()
                        .writeValueAsString(errorResult);
                e.getSession().sendMessage(new TextMessage(errorJson));
                e.getSession().close(CloseStatus.SERVER_ERROR);
            } catch (IOException ioException) {
                logger.error("发送WebSocket错误消息失败: {}", ioException.getMessage());
            }
        }

        return Result.error("WebSocket连接异常");
    }

    // ==================== 工具方法 ====================

    /**
     * 统一的异常日志记录
     */
    private void logException(String type, HttpServletRequest request, Exception e, boolean isError) {
        String currentUser = getCurrentUser(request);
        String logMessage = String.format("%s - 时间: %s - URI: %s - 方法: %s - 用户: %s - 错误: %s",
                type, LocalDateTime.now(), request.getRequestURI(), request.getMethod(),
                currentUser, e.getMessage());

        if (isError) {
            logger.error(logMessage, e);
        } else {
            logger.warn(logMessage);
        }
    }

    /**
     * 获取当前用户信息（用于日志记录）
     */
    private String getCurrentUser(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            String username = (String) request.getAttribute("currentUsername");
            if (userId != null && username != null) {
                return String.format("ID:%s,用户名:%s", userId, username);
            }
        } catch (Exception e) {
            // 忽略获取用户信息时的异常
        }
        return "未知用户";
    }

    /**
     * 判断是否为开发环境
     */
    private boolean isDevelopment() {
        // 可以通过配置判断环境，这里简化处理
        String env = System.getProperty("spring.profiles.active", "dev");
        return "dev".equals(env) || "development".equals(env) || "test".equals(env);
    }

    // ==================== 自定义异常类 ====================

    /**
     * 自定义业务异常
     */
    public static class BusinessException extends RuntimeException {
        private int code;

        public BusinessException(String message) {
            super(message);
            this.code = Result.ERROR_CODE;
        }

        public BusinessException(int code, String message) {
            super(message);
            this.code = code;
        }

        public BusinessException(String message, Throwable cause) {
            super(message, cause);
            this.code = Result.ERROR_CODE;
        }

        public int getCode() {
            return code;
        }
    }

    /**
     * WebSocket异常
     */
    public static class WebSocketException extends RuntimeException {
        private WebSocketSession session;
        private String sessionId;

        public WebSocketException(String message, WebSocketSession session) {
            super(message);
            this.session = session;
            this.sessionId = session != null ? session.getId() : null;
        }

        public WebSocketException(String message, Throwable cause, WebSocketSession session) {
            super(message, cause);
            this.session = session;
            this.sessionId = session != null ? session.getId() : null;
        }

        public WebSocketSession getSession() {
            return session;
        }

        public String getSessionId() {
            return sessionId;
        }
    }
}