package com.yue.bksbrwsle.common;

import java.io.Serializable;

/**
 * 统一响应结果类，用于封装请求响应数据，包括状态码、消息、数据等信息
 * 状态码：用于表示请求是否成功、失败、参数错误、未授权、禁止访问、资源不存在等状态
 * 消息：用于描述请求的结果、错误原因、提示信息等内容
 * 数据：用于返回请求的结果数据，如查询结果、创建结果、更新结果等
 */
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    // 状态码常量
    public static final int SUCCESS_CODE = 200; //请求成功
    public static final int ERROR_CODE = 500; //服务器端代码执行出错
    public static final int PARAM_ERROR_CODE = 400; //请求参数错误
    public static final int UNAUTHORIZED_CODE = 401; //未授权
    public static final int FORBIDDEN_CODE = 403; //禁止访问
    public static final int NOT_FOUND_CODE = 404; //请求的资源不存在

    // 消息常量
    public static final String SUCCESS_MSG = "操作成功";
    public static final String ERROR_MSG = "操作失败";

    private int code;
    private String msg;
    private Object data;

    // 私有构造器，通过静态方法创建实例
    private Result() {}

    private Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 成功响应方法
    /**
     * 默认成功响应，无返回数据和自定义消息
     * 适用场景：简单操作成功且无需返回数据和特殊提示，如删除操作成功
     */
    public static Result success() { return new Result(SUCCESS_CODE, SUCCESS_MSG, null);}

    /**
     * 带自定义成功消息的响应，无返回数据
     * 适用场景：操作成功需要自定义提示信息但无需返回数据，如"注销成功"等特定提示
     */
    public static Result success(String msg) {
        return new Result(SUCCESS_CODE, msg, null);
    }

    /**
     * 带返回数据的成功响应，使用默认成功消息
     * 适用场景：查询类操作成功需要返回数据，如列表查询、详情查询等
     */
    public static Result success(Object data) { return new Result(SUCCESS_CODE, SUCCESS_MSG, data);}

    /**
     * 带自定义消息和返回数据的成功响应
     * 适用场景：需要自定义成功提示且返回数据的操作，如"订单创建成功"并返回订单信息
     */
    public static Result success(String msg, Object data) { return new Result(SUCCESS_CODE, msg, data);}


    // 错误响应方法
    /**
     * 默认错误响应，使用默认错误码和消息
     * 适用场景：服务器端发生未知错误或无需详细说明的错误
     */
    public static Result error() {
        return new Result(ERROR_CODE, ERROR_MSG, null);
    }

    /**
     * 带自定义错误消息的响应，使用默认错误码
     * 适用场景：服务器端错误且需要说明具体错误原因，如"数据库连接失败"
     */
    public static Result error(String msg) {
        return new Result(ERROR_CODE, msg, null);
    }

    /**
     * 带自定义错误码和消息的响应
     * 适用场景：需要使用非预定义错误码的特殊错误场景，如第三方服务调用失败等
     */
    public static Result error(int code, String msg) {
        return new Result(code, msg, null);
    }

    // 特定场景响应方法
    /**
     * 参数错误响应
     * 适用场景：请求参数验证失败，如参数格式错误、缺失必填参数、参数值超出范围等
     */
    public static Result paramError(String msg) {return new Result(PARAM_ERROR_CODE, msg, null);
    }

    /**
     * 未授权响应
     * 适用场景：用户未登录、登录状态过期或未提供有效认证信息时访问受保护资源
     */
    public static Result unauthorized(String msg) {
        return new Result(UNAUTHORIZED_CODE, msg, null);
    }

    /**
     * 禁止访问响应
     * 适用场景：用户已认证但无权限访问目标资源，如普通用户尝试访问管理员接口
     */
    public static Result forbidden(String msg) {
        return new Result(FORBIDDEN_CODE, msg, null);
    }

    /**
     * 资源不存在响应
     * 适用场景：请求的资源不存在，如查询不存在的ID记录、访问不存在的接口路径等
     */
    public static Result notFound(String msg) {
        return new Result(NOT_FOUND_CODE, msg, null);
    }

    // 链式调用方法
    public Result code(int code) {
        this.code = code;
        return this;
    }

    public Result msg(String msg) {
        this.msg = msg;
        return this;
    }

    public Result data(Object data) {
        this.data = data;
        return this;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Object getData() {
        return data;
    }

    // 判断是否成功
    public boolean isSuccess() {
        return this.code == SUCCESS_CODE;
    }
}
