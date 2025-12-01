package com.yue.bksbrwsle.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.time.LocalDate;

/**
 * 统计分析查询DTO
 */
@Data
public class StatisticsQueryReqDTO {
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate; // 开始日期
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate; // 结束日期
    
    private Long categoryId; // 分类ID（可选）
    
    private Long userId; // 用户ID（用于个人统计）

    @Min(value = 1, message = "时间类型：1-日，2-周，3-月")
    @Max(value = 3, message = "时间类型：1-日，2-周，3-月")
    private Integer timeType = 1; // 时间类型：1-日，2-周，3-月
}