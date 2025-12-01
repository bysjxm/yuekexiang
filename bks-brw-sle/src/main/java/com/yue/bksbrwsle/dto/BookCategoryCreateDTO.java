package com.yue.bksbrwsle.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 用于创建图书分类的DTO对象，接收前端传入的分类名称和描述信息
 */

@Data
public class BookCategoryCreateDTO {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称最多50字符")
    private String categoryName; // 分类名称
    
    @Size(max = 500, message = "分类描述最多500字符")
    private String description; // 分类描述
}