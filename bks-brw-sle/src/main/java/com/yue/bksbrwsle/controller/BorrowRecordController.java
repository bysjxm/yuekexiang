package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BorrowCreateDTO;
import com.yue.bksbrwsle.dto.BorrowQueryReqDTO;
import com.yue.bksbrwsle.dto.BorrowUpdateDTO;
import com.yue.bksbrwsle.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 借阅记录控制器
 */

@RestController
@RequestMapping("/api/borrow")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService; // 用于调用借阅记录的业务方法

    // 借阅图书 - 仅普通用户
    @PostMapping("/borrowBook")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result borrowBook(@Validated @RequestBody BorrowCreateDTO borrowCreateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = borrowRecordService.borrowBook(borrowCreateDTO);
        // 3.返回结果
        return result;
    }

    // 归还图书 - 仅普通用户
    @PostMapping("/returnBook/{borrowId}")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result returnBook(@PathVariable Long borrowId) {
        // 1.接收参数
        // 2.调用业务
        Result result = borrowRecordService.returnBook(borrowId);
        // 3.返回结果
        return result;
    }

    // 更新借阅记录 - 仅管理员
    @PutMapping("/updateRecord")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateBorrowRecord(@Validated @RequestBody BorrowUpdateDTO updateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = borrowRecordService.updateBorrowRecord(updateDTO);
        // 3.返回结果
        return result;
    }

    // 根据ID获取借阅记录详情 - 所有登录用户
    @GetMapping("/getRecord/{id}")
    @YueKeXiangRequirePermission
    public Result getBorrowRecordById(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = borrowRecordService.getBorrowRecordById(id);
        // 3.返回结果
        return result;
    }

    // 分页查询借阅记录列表 - 仅管理员
    @GetMapping("/list")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getBorrowRecordList(BorrowQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = borrowRecordService.getBorrowRecordList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 查询个人借阅记录 - 所有登录用户
    @GetMapping("/myRecords")
    @YueKeXiangRequirePermission
    public Result getMyBorrowRecords(BorrowQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = borrowRecordService.getMyBorrowRecords(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 自动更新借阅状态（定时任务调用） - 仅管理员(测试使用)
    @PostMapping("/autoUpdateStatus")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result autoUpdateBorrowStatus() {
        // 1.调用业务
        borrowRecordService.autoUpdateBorrowStatus();
        // 2.返回结果
        return Result.success("借阅状态自动更新完成");
    }
}