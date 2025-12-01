package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.PageQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceCreateDTO;
import com.yue.bksbrwsle.dto.ServiceQueryReqDTO;
import com.yue.bksbrwsle.dto.ServiceReplyDTO;

/**
 * 客服记录服务接口
 */
public interface ServiceRecordService {

    // 发送咨询（普通用户）- 指定目标客服
    Result createServiceRecord(ServiceCreateDTO createDTO, Long currentUserId);

    // 回复咨询（管理员）
    Result replyServiceRecord(ServiceReplyDTO replyDTO, Long currentAdminId);

    // 根据ID获取客服记录详情
    Result getServiceRecordById(Long id);

    // 分页查询客服记录列表（管理员）
    Result getServiceRecordList(ServiceQueryReqDTO queryDTO);

    // 查询个人咨询记录（普通用户）
    Result getMyServiceRecords(ServiceQueryReqDTO queryDTO, Long currentUserId);

    // 删除客服记录（管理员）
    Result deleteServiceRecord(Long id);

    // 开始与指定客服实时聊天
    Result startRealTimeChat(Long currentUserId, Long targetAdminId);

    // 获取用户聊天历史记录（按时间倒序）
    Result getUserChatHistory(PageQueryReqDTO queryDTO, Long userId);

    // 获取管理员聊天历史记录（按时间倒序）
    Result getAdminChatHistory(PageQueryReqDTO queryDTO, Long adminId);

    // 获取管理员与指定用户的聊天记录
    Result getChatWithUser(PageQueryReqDTO queryDTO, Long adminId, Long userId);

    // 获取在线客服列表
    Result getOnlineAdmins();
}