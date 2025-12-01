package com.yue.bksbrwsle.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 用于更新图书信息的DTO对象，接收前端传入的更新字段
 */

@Data
public class BookUpdateDTO {
    
    @NotNull(message = "图书ID不能为空")
    private Long id; // 图书ID
    
    @NotBlank(message = "图书名称不能为空")
    @Size(max = 200, message = "图书名称最多200字符")
    private String bookName; // 图书名称
    
    @NotBlank(message = "ISBN编号不能为空")
    @Size(max = 20, message = "ISBN编号最多20字符")
    private String isbn; // ISBN编号
    
    @NotBlank(message = "作者不能为空")
    @Size(max = 100, message = "作者最多100字符")
    private String author; // 作者
    
    @NotBlank(message = "出版社不能为空")
    @Size(max = 100, message = "出版社最多100字符")
    private String publisher; // 出版社
    
    @NotNull(message = "出版日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate; // 出版日期
    
    @NotNull(message = "分类ID不能为空")
    private Long categoryId; // 图书分类ID
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price; // 售价
    
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock; // 库存
    
    @NotNull(message = "状态不能为空")
    @Max(value = 1, message = "状态只能为0或1")
    private Integer status; // 图书状态(状态：0-下架，1-上架)
    
    @Size(max = 255, message = "封面URL最多255字符")
    private String coverUrl; // 图书封面URL
    
    private String description; // 图书简介
}