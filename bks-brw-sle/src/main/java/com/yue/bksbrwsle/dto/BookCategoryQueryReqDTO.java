package com.yue.bksbrwsle.dto;

import lombok.Data;

/**
 * 用于查询图书分类的请求参数对象，接收前端传入的查询条件
 */

@Data
public class BookCategoryQueryReqDTO {
    
    private String categoryName; // 分类名称（模糊查询）
    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10; // 每页显示条数
}