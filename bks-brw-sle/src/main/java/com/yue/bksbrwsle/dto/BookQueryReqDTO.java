package com.yue.bksbrwsle.dto;

import lombok.Data;

/**
 * 用于查询图书的请求参数对象，接收前端传入的查询条件
 */

@Data
public class BookQueryReqDTO {
    
    private String bookName; // 图书名称（模糊查询）
    private String isbn; // ISBN编号（精确查询）
    private String author; // 作者（模糊查询）
    private Long categoryId; // 图书分类ID
    private Integer status; // 图书状态
    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10; // 每页显示条数
}