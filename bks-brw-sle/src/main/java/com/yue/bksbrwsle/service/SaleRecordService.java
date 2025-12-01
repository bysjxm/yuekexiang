package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.SaleCreateDTO;
import com.yue.bksbrwsle.dto.SaleQueryReqDTO;
import com.yue.bksbrwsle.dto.SaleUpdateDTO;

/**
 * 销售记录服务接口
 */
public interface SaleRecordService {

    // 创建销售记录（购买图书）
    Result createSaleRecord(SaleCreateDTO saleCreateDTO);

    // 更新销售记录（仅管理员）
    Result updateSaleRecord(SaleUpdateDTO updateDTO);

    // 根据ID获取销售记录详情
    Result getSaleRecordById(Long id);

    // 分页查询销售记录列表（管理员）
    Result getSaleRecordList(SaleQueryReqDTO queryDTO);

    // 查询个人购买记录
    Result getMyPurchaseRecords(SaleQueryReqDTO queryDTO, Long currentUserId);

    // 删除销售记录（仅管理员）
    Result deleteSaleRecord(Long id);
}