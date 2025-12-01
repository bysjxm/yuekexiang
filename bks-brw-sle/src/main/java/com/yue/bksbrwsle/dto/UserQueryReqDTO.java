package com.yue.bksbrwsle.dto;

import lombok.Data;

/**
 * 用于查询用户信息的请求DTO，接收前端传入的查询条件
 */

@Data
public class UserQueryReqDTO {

    private String username; // 用户名
    private String realName; // 真实姓名
    private String phone; // 手机号
    private String email; // 邮箱
    private Integer role; // 角色(角色：0-普通用户，1-管理员)
    private Integer status; // 状态(状态：0-禁用，1-正常)
    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10; // 每页显示条数
}