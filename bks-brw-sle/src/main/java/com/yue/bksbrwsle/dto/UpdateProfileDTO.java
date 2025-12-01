package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 用于更新用户信息的DTO对象，接收前端传入的更新字段
 */

@Data
public class UpdateProfileDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名最多50字符")
    private String username; // 用户名

    @NotBlank(message = "真实姓名不能为空")
    @Size(min = 3, max = 50, message = "真实姓名最多50字符")
    private String realName; // 真实姓名
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone; // 手机号
    
    @Email(message = "邮箱格式不正确")
    private String email; // 邮箱

    private String avatar; // 头像URL
}