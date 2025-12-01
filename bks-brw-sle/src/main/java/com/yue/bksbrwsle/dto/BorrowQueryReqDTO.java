package com.yue.bksbrwsle.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 用于查询借阅信息的请求DTO，接收前端传入的查询条件
 */

@Data
public class BorrowQueryReqDTO {
    
    private Long userId; // 用户ID（管理员查询时使用）
    private Long bookId; // 图书ID
    private Integer status; // 借阅状态
    private String bookName; // 图书名称（模糊查询）
    private String username; // 用户名（模糊查询）

    // 借阅日期范围查询
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startTime; // 开始日期

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime; // 结束日期

    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10; // 每页显示条数
}