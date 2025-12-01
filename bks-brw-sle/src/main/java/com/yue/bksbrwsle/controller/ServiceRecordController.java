package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.PageQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceCreateDTO;
import com.yue.bksbrwsle.dto.ServiceQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceReplyDTO;
import com.yue.bksbrwsle.service.ServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 客服记录控制器
 */

@RestController
@RequestMapping("/api/service")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService; // 用于调用客服记录的业务方法

    // 发送咨询（指定客服）- 仅普通用户
    @PostMapping("/sendConsultation")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result sendConsultation(@Validated @RequestBody ServiceCreateDTO createDTO, HttpServletRequest request) {
        // 1.接受参数，获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.createServiceRecord(createDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 回复咨询 - 仅管理员
    @PutMapping("/replyConsultation")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result replyConsultation(@Validated @RequestBody ServiceReplyDTO replyDTO, HttpServletRequest request) {
        // 1.接收参数，获取当前管理员ID
        Long currentAdminId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.replyServiceRecord(replyDTO, currentAdminId);
        // 3.返回结果
        return result;
    }

    // 开始与指定客服实时聊天 - 所有登录用户
    @PostMapping("/startChat/{adminId}")
    @YueKeXiangRequirePermission
    public Result startRealTimeChat(@PathVariable Long adminId, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.startRealTimeChat(currentUserId, adminId);
        // 3.返回结果
        return result;
    }

    // 获取用户聊天历史记录 - 仅普通用户
    @GetMapping("/userChatHistory")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result getUserChatHistory(PageQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.getUserChatHistory(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 获取管理员聊天历史记录 - 仅管理员
    @GetMapping("/adminChatHistory")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getAdminChatHistory(PageQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前管理员ID
        Long currentAdminId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.getAdminChatHistory(queryDTO, currentAdminId);
        // 3.返回结果
        return result;
    }

    // 获取与指定用户的聊天记录 - 仅管理员
    @GetMapping("/chatWithUser/{userId}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getChatWithUser(@PathVariable Long userId, PageQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前管理员ID
        Long currentAdminId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.getChatWithUser(queryDTO, currentAdminId, userId);
        // 3.返回结果
        return result;
    }

    // 根据ID获取客服记录详情 - 所有登录用户
    @GetMapping("/getRecord/{id}")
    @YueKeXiangRequirePermission
    public Result getServiceRecordById(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = serviceRecordService.getServiceRecordById(id);
        // 3.返回结果
        return result;
    }

    // 分页查询客服记录列表 - 仅管理员
    @GetMapping("/list")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getServiceRecordList(ServiceQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = serviceRecordService.getServiceRecordList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 查询个人咨询记录 - 仅普通用户
    @GetMapping("/myRecords")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result getMyServiceRecords(ServiceQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = serviceRecordService.getMyServiceRecords(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    // 删除客服记录 - 仅管理员
    @DeleteMapping("/deleteRecord/{id}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result deleteServiceRecord(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = serviceRecordService.deleteServiceRecord(id);
        // 3.返回结果
        return result;
    }

    // 获取在线客服列表 - 所有登录用户
    @GetMapping("/onlineAdmins")
    @YueKeXiangRequirePermission
    public Result getOnlineAdmins() {
        // 1.调用业务
        Result result = serviceRecordService.getOnlineAdmins();
        // 2.返回结果
        return result;
    }
}