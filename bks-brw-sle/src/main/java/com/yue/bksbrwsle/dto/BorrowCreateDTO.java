package com.yue.bksbrwsle.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 用于创建借阅信息的DTO对象。接收前端传入的图书ID、用户ID、应还日期。
 */

@Data
public class BorrowCreateDTO {
    
    @NotNull(message = "图书ID不能为空")
    private Long bookId; // 图书ID
    
    @NotNull(message = "用户ID不能为空")
    private Long userId; // 用户ID
    
    @NotNull(message = "应还日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate; // 应还日期
}