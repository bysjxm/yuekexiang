package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.SaleCreateDTO;
import com.yue.bksbrwsle.dto.SaleQueryReqDTO;
import com.yue.bksbrwsle.dto.SaleUpdateDTO;
import com.yue.bksbrwsle.service.SaleRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 销售记录控制器
 */

@RestController
@RequestMapping("/api/sale")
public class SaleRecordController {

    @Autowired
    private SaleRecordService saleRecordService; // 用于调用销售记录的业务方法

    // 购买图书 - 仅普通用户
    @PostMapping("/purchaseBook")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result purchaseBook(@Validated @RequestBody SaleCreateDTO saleCreateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = saleRecordService.createSaleRecord(saleCreateDTO);
        // 3.返回结果
        return result;
    }

    // 更新销售记录 - 仅管理员
    @PutMapping("/updateRecord")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateSaleRecord(@Validated @RequestBody SaleUpdateDTO updateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = saleRecordService.updateSaleRecord(updateDTO);
        // 3.返回结果
        return result;
    }

    // 根据ID获取销售记录详情 - 所有登录用户
    @GetMapping("/getRecord/{id}")
    @YueKeXiangRequirePermission
    public Result getSaleRecordById(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = saleRecordService.getSaleRecordById(id);
        // 3.返回结果
        return result;
    }

    // 分页查询销售记录列表 - 仅管理员
    @GetMapping("/list")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getSaleRecordList(SaleQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = saleRecordService.getSaleRecordList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 查询个人购买记录 - 所有登录用户
    @GetMapping("/myPurchases")
    @YueKeXiangRequirePermission
    public Result getMyPurchaseRecords(SaleQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = saleRecordService.getMyPurchaseRecords(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 删除销售记录 - 仅管理员
    @DeleteMapping("/deleteRecord/{id}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result deleteSaleRecord(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = saleRecordService.deleteSaleRecord(id);
        // 3.返回结果
        return result;
    }
}