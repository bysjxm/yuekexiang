

package com.yue.bksbrwsle.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 图书排行查询DTO
 */
@Data
public class BookRankQueryReqDTO {
    
    @NotNull(message = "排行类型不能为空")
    @Min(value = 1, message = "排行类型：1-借阅排行，2-销售排行")
    @Max(value = 2, message = "排行类型：1-借阅排行，2-销售排行")
    private Integer rankType; // 1-借阅排行，2-销售排行

    @Min(value = 1, message = "排行数量至少为1")
    @Max(value = 100, message = "排行数量最多为100")
    private Integer limit = 10; // 排行数量，默认10
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate; // 开始日期（可选）
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate; // 结束日期（可选）
}