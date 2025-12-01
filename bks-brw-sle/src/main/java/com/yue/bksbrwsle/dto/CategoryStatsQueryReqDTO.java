package com.yue.bksbrwsle.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 分类统计查询DTO
 */
@Data
public class CategoryStatsQueryReqDTO {
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate; // 开始日期
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate; // 结束日期
}