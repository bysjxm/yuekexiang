package com.yue.bksbrwsle.dto;

import lombok.Data;

/**
 * 用于分页查询的请求参数对象，接收前端传入的分页参数
 */

@Data
public class PageQueryReqDTO {

    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 20; // 每页显示条数
}