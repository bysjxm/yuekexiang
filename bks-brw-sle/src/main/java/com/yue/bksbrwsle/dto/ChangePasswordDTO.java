package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 用于修改密码的DTO对象，接收前端传入的更新字段
 */

@Data
public class ChangePasswordDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId; // 用户ID

    @NotBlank(message = "旧密码不能为空")
    private String oldPassword; // 旧密码
    
    @NotBlank(message = "新密码不能为空")
    @Size(min = 3, max = 20, message = "新密码长度3-20字符")
    private String newPassword; // 新密码
}