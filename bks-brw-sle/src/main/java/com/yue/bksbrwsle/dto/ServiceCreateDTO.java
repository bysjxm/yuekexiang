package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用于创建咨询的DTO对象，接收前端传入的咨询内容和目标客服ID
 */

@Data
public class ServiceCreateDTO {

    @NotBlank(message = "咨询内容不能为空")
    private String content; // 咨询内容

    @NotNull(message = "目标客服ID不能为空")
    private Long targetAdminId; // 目标客服ID（用户选择的具体客服）
}