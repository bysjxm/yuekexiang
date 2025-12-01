package com.yue.bksbrwsle.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 用于更新借阅记录的DTO对象，接收前端传入的更新字段
 */

@Data
public class BorrowUpdateDTO {
    
    @NotNull(message = "借阅记录ID不能为空")
    private Long id; // 借阅记录ID

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime dueDate; // 应还日期

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime returnDate; // 归还日期
    
    private Integer status; // 借阅状态
}