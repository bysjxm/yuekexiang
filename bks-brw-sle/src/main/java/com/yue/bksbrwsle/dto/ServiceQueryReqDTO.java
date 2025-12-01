package com.yue.bksbrwsle.dto;

import lombok.Data;

/**
 * 用于查询服务记录的请求DTO，接收前端传入的查询条件
 */

@Data
public class ServiceQueryReqDTO {
    
    private Long userId; // 用户ID（管理员查询时使用）
    private Long adminId; // 客服ID（用于筛选指定客服的记录）
    private String username; // 用户名（模糊查询）
    private Integer status; // 状态(状态：0-未回复，1-已回复)
    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10; // 每页显示条数
}