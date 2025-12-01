package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 用于创建销售记录的DTO对象，接收前端传入的图书ID、用户ID和销售价格
 */

@Data
public class SaleCreateDTO {
    
    @NotNull(message = "图书ID不能为空")
    private Long bookId; // 图书ID
    
    @NotNull(message = "用户ID不能为空")
    private Long userId; // 用户ID
    
    @NotNull(message = "销售价格不能为空")
    @DecimalMin(value = "0.01", message = "销售价格必须大于0")
    private BigDecimal salePrice; // 销售价格
}