package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 用于创建用户的DTO对象，接收前端传入的用户名、密码、角色信息
 */

@Data
public class UserCreateDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度3-50字符")
    private String username; // 用户名
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 3, max = 20, message = "密码长度3-20字符")
    private String password; // 密码

    private Integer role; // 角色(角色：0-普通用户，1-管理员)
}