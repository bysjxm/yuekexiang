package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用于接收客服回复的DTO对象，接收前端传入的回复内容
 */

@Data
public class ServiceReplyDTO {

    @NotNull(message = "客服记录ID不能为空")
    private Long id; // 客服记录ID

    @NotBlank(message = "回复内容不能为空")
    private String replyContent; // 回复内容
}