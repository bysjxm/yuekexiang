package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.config.ServiceWebSocketHandler;
import com.yue.bksbrwsle.dto.PageQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceCreateDTO;
import com.yue.bksbrwsle.dto.ServiceQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceReplyDTO;
import com.yue.bksbrwsle.entity.ServiceRecord;
import com.yue.bksbrwsle.entity.User;
import com.yue.bksbrwsle.mapper.ServiceRecordMapper;
import com.yue.bksbrwsle.mapper.UserMapper;
import com.yue.bksbrwsle.service.ServiceRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 客服记录服务实现类
 */

@Slf4j
@Service
public class ServiceRecordServiceImpl implements ServiceRecordService {

    @Autowired
    private ServiceRecordMapper serviceRecordMapper; // 用于操作客服记录表

    @Autowired
    private UserMapper userMapper; // 用于操作用户表

    @Autowired
    private ServiceWebSocketHandler webSocketHandler; // 用于WebSocket通信

    // 发送咨询（普通用户）- 指定目标客服
    @Override
    public Result createServiceRecord(ServiceCreateDTO createDTO, Long currentUserId) {

        // 1.检查用户是否存在且状态正常
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return Result.notFound("用户不存在");
        }
        if (user.getStatus() == 0) {
            return Result.error("用户账号已被禁用，无法发送咨询");
        }

        // 2.检查目标客服是否存在且为管理员
        User targetAdmin = userMapper.selectById(createDTO.getTargetAdminId());
        if (targetAdmin == null) {
            return Result.notFound("目标客服不存在");
        }
        if (targetAdmin.getRole() != 1) {
            return Result.error("目标用户不是客服人员");
        }
        if (targetAdmin.getStatus() == 0) {
            return Result.error("目标客服账号已被禁用");
        }

        // 3.构建客服记录对象
        ServiceRecord serviceRecord = new ServiceRecord();
        serviceRecord.setUserId(currentUserId);
        serviceRecord.setAdminId(createDTO.getTargetAdminId()); // 设置目标客服ID
        serviceRecord.setContent(createDTO.getContent());
        serviceRecord.setStatus(0); // 默认状态为未回复

        // 4.保存客服记录到数据库
        int rows = serviceRecordMapper.insert(serviceRecord);

        if (rows > 0) {
            // 5.通过WebSocket实时通知指定客服
            try {
                ServiceWebSocketHandler.ChatMessage realtimeMessage = new ServiceWebSocketHandler.ChatMessage();
                realtimeMessage.setType("user_message");
                realtimeMessage.setSenderId(currentUserId);
                realtimeMessage.setSenderName(user.getUsername());
                realtimeMessage.setSenderAvatar(user.getAvatar());
                realtimeMessage.setSenderRole(0); // 用户角色
                realtimeMessage.setTargetAdminId(createDTO.getTargetAdminId()); // 指定目标客服
                realtimeMessage.setContent(createDTO.getContent());
                realtimeMessage.setTimestamp(System.currentTimeMillis());

                // 只发送给指定客服
                webSocketHandler.sendToAdmin(createDTO.getTargetAdminId(), realtimeMessage);

                // 确认消息已发送给用户
                realtimeMessage.setType("message_sent");
                webSocketHandler.sendToUser(currentUserId, realtimeMessage);

                log.info("用户 {} 发送咨询给客服 {}，内容: {}", currentUserId, createDTO.getTargetAdminId(), createDTO.getContent());

            } catch (Exception e) {
                log.warn("实时通知客服失败: {}", e.getMessage());
                // 不因为WebSocket失败而影响主要业务
            }

            return Result.success("咨询发送成功");
        } else {
            return Result.error("咨询发送失败");
        }
    }

    // 回复咨询（管理员）
    @Override
    public Result replyServiceRecord(ServiceReplyDTO replyDTO, Long currentAdminId) {

        // 1.查询客服记录
        ServiceRecord serviceRecord = serviceRecordMapper.selectById(replyDTO.getId());
        if (serviceRecord == null) {
            return Result.notFound("咨询记录不存在");
        }

        // 2.检查是否已回复
        if (serviceRecord.getStatus() == 1) {
            return Result.error("该咨询已回复，请勿重复操作");
        }

        // 3.检查是否有权限回复（必须是记录中的客服）
        if (!serviceRecord.getAdminId().equals(currentAdminId)) {
            return Result.forbidden("您无权回复此咨询");
        }

        // 4.构建更新对象
        ServiceRecord updateRecord = new ServiceRecord();
        updateRecord.setId(replyDTO.getId());
        updateRecord.setAdminId(currentAdminId);
        updateRecord.setReplyContent(replyDTO.getReplyContent());
        updateRecord.setStatus(1); // 更新状态为已回复

        // 5.执行数据库更新
        int rows = serviceRecordMapper.updateById(updateRecord);

        if (rows > 0) {
            // 6.通过WebSocket实时推送回复给用户
            try {
                ServiceWebSocketHandler.ChatMessage realtimeMessage = new ServiceWebSocketHandler.ChatMessage();
                realtimeMessage.setType("admin_message");
                realtimeMessage.setSenderId(currentAdminId);
                realtimeMessage.setSenderRole(1);
                realtimeMessage.setTargetUserId(serviceRecord.getUserId());
                realtimeMessage.setContent(replyDTO.getReplyContent());
                realtimeMessage.setTimestamp(System.currentTimeMillis());

                // 查询管理员信息
                User admin = userMapper.selectById(currentAdminId);
                if (admin != null) {
                    realtimeMessage.setSenderName(admin.getRealName() != null ?
                            admin.getRealName() : admin.getUsername());
                    realtimeMessage.setSenderAvatar(admin.getAvatar() != null ?
                            admin.getAvatar() : "/upload/avatar/user.png");
                } else {
                    realtimeMessage.setSenderName("客服");
                    realtimeMessage.setSenderAvatar("/upload/avatar/user.png");
                }

                // 发送给指定用户
                webSocketHandler.sendToUser(serviceRecord.getUserId(), realtimeMessage);

                log.info("管理员 {} 回复用户 {}，内容: {}", currentAdminId, serviceRecord.getUserId(), replyDTO.getReplyContent());

            } catch (Exception e) {
                log.warn("实时推送回复失败: {}", e.getMessage());
                // 不因为WebSocket失败而影响主要业务
            }

            return Result.success("回复成功");
        } else {
            return Result.error("回复失败");
        }
    }

    // 开始与指定客服实时聊天
    @Override
    public Result startRealTimeChat(Long currentUserId, Long targetAdminId) {
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return Result.notFound("用户不存在");
        }

        // 检查目标客服是否存在且为管理员
        User targetAdmin = userMapper.selectById(targetAdminId);
        if (targetAdmin == null) {
            return Result.notFound("目标客服不存在");
        }
        if (targetAdmin.getRole() != 1) {
            return Result.error("目标用户不是客服人员");
        }

        try {
            // 通知指定客服有新用户开始聊天
            ServiceWebSocketHandler.ChatMessage chatStartMessage = new ServiceWebSocketHandler.ChatMessage();
            chatStartMessage.setType("start_chat");
            chatStartMessage.setSenderId(currentUserId);
            chatStartMessage.setSenderName(user.getUsername());
            chatStartMessage.setTargetAdminId(targetAdminId);
            chatStartMessage.setContent("用户开始在线咨询");
            chatStartMessage.setTimestamp(System.currentTimeMillis());

            webSocketHandler.sendToAdmin(targetAdminId, chatStartMessage);

            log.info("用户 {} 开始与客服 {} 聊天", currentUserId, targetAdminId);

            return Result.success("聊天已开始");

        } catch (Exception e) {
            log.error("开始实时聊天失败: {}", e.getMessage());
            return Result.error("开始聊天失败");
        }
    }

    // 获取用户聊天历史记录（按时间倒序）
    @Override
    public Result getUserChatHistory(PageQueryReqDTO queryDTO, Long userId) {
        // 1.创建分页对象
        Page<ServiceRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getUserId, userId)
                .orderByDesc(ServiceRecord::getCreateTime);

        // 3.执行分页查询
        IPage<ServiceRecord> historyPage = serviceRecordMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(historyPage);
    }

    // 获取管理员聊天历史记录（按时间倒序）
    @Override
    public Result getAdminChatHistory(PageQueryReqDTO queryDTO, Long adminId) {
        // 1.创建分页对象
        Page<ServiceRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getAdminId, adminId)
                .orderByDesc(ServiceRecord::getCreateTime);

        // 3.执行分页查询
        IPage<ServiceRecord> historyPage = serviceRecordMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(historyPage);
    }

    // 获取管理员与指定用户的聊天记录
    @Override
    public Result getChatWithUser(PageQueryReqDTO queryDTO, Long adminId, Long userId) {
        // 1.创建分页对象
        Page<ServiceRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getAdminId, adminId)
                .eq(ServiceRecord::getUserId, userId)
                .orderByDesc(ServiceRecord::getCreateTime);

        // 3.执行分页查询
        IPage<ServiceRecord> historyPage = serviceRecordMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(historyPage);
    }

    // 获取在线客服列表
    @Override
    public Result getOnlineAdmins() {
        try {
            java.util.Set<Long> onlineAdmins = webSocketHandler.getOnlineAdmins();

            // 获取在线客服的详细信息
            java.util.List<Map<String, Object>> adminList = new java.util.ArrayList<>();
            for (Long adminId : onlineAdmins) {
                User admin = userMapper.selectById(adminId);
                if (admin != null && admin.getStatus() == 1) {
                    Map<String, Object> adminInfo = new HashMap<>();
                    adminInfo.put("id", admin.getId());
                    adminInfo.put("username", admin.getUsername());
                    adminInfo.put("realName", admin.getRealName());
                    adminInfo.put("avatar", admin.getAvatar());
                    adminList.add(adminInfo);
                }
            }

            return Result.success("获取在线客服成功", adminList);
        } catch (Exception e) {
            log.error("获取在线客服列表失败: {}", e.getMessage());
            return Result.error("获取在线客服失败");
        }
    }

    // 根据ID获取客服记录详情
    @Override
    public Result getServiceRecordById(Long id) {

        // 1.参数校验
        if (id == null) {
            return Result.paramError("客服记录ID不能为空");
        }

        // 2.查询客服记录
        ServiceRecord serviceRecord = serviceRecordMapper.selectById(id);
        if (serviceRecord == null) {
            return Result.notFound("客服记录不存在");
        }

        return Result.success("获取客服记录详情成功", serviceRecord);
    }

    // 分页查询客服记录列表（管理员）
    @Override
    public Result getServiceRecordList(ServiceQueryReqDTO queryDTO) {

        // 1.创建分页对象
        Page<ServiceRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();

        // 用户ID筛选
        wrapper.eq(queryDTO.getUserId() != null, ServiceRecord::getUserId, queryDTO.getUserId());

        // 客服ID筛选
        wrapper.eq(queryDTO.getAdminId() != null, ServiceRecord::getAdminId, queryDTO.getAdminId());

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, ServiceRecord::getStatus, queryDTO.getStatus());

        // 按创建时间降序
        wrapper.orderByDesc(ServiceRecord::getCreateTime);

        // 3.执行分页查询
        IPage<ServiceRecord> servicePage = serviceRecordMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(servicePage);
    }

    // 查询个人咨询记录（普通用户）
    @Override
    public Result getMyServiceRecords(ServiceQueryReqDTO queryDTO, Long currentUserId) {

        // 1.创建分页对象
        Page<ServiceRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件（固定查询当前用户的记录）
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getUserId, currentUserId);

        // 客服ID筛选
        wrapper.eq(queryDTO.getAdminId() != null, ServiceRecord::getAdminId, queryDTO.getAdminId());

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, ServiceRecord::getStatus, queryDTO.getStatus());

        // 按创建时间降序
        wrapper.orderByDesc(ServiceRecord::getCreateTime);

        // 3.执行分页查询
        IPage<ServiceRecord> servicePage = serviceRecordMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(servicePage);
    }

    // 删除客服记录（管理员）
    @Override
    public Result deleteServiceRecord(Long id) {

        // 1.检查客服记录是否存在
        ServiceRecord serviceRecord = serviceRecordMapper.selectById(id);
        if (serviceRecord == null) {
            return Result.notFound("客服记录不存在");
        }

        // 2.删除客服记录
        int rows = serviceRecordMapper.deleteById(id);

        return rows > 0 ? Result.success("客服记录删除成功") : Result.error("客服记录删除失败");
    }
}