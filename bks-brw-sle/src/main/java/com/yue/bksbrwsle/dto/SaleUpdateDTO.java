package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 用于更新销售记录的DTO对象，接收前端传入的更新字段
 */

@Data
public class SaleUpdateDTO {
    
    @NotNull(message = "销售记录ID不能为空")
    private Long id; // 销售记录ID
    
    private Long userId; // 用户ID
    
    private Long bookId; // 图书ID
    
    private BigDecimal salePrice; // 销售价格
}