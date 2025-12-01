package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BorrowCreateDTO;
import com.yue.bksbrwsle.dto.BorrowQueryReqDTO;
import com.yue.bksbrwsle.dto.BorrowUpdateDTO;

/**
 * 借阅记录服务接口
 */

public interface BorrowRecordService {

    // 借阅图书
    Result borrowBook(BorrowCreateDTO borrowCreateDTO);

    // 归还图书
    Result returnBook(Long borrowId);

    // 更新借阅记录（仅管理员）
    Result updateBorrowRecord(BorrowUpdateDTO updateDTO);

    // 根据ID获取借阅记录详情
    Result getBorrowRecordById(Long id);

    // 分页查询借阅记录列表（管理员）
    Result getBorrowRecordList(BorrowQueryReqDTO queryDTO);

    // 查询个人借阅记录
    Result getMyBorrowRecords(BorrowQueryReqDTO queryDTO, Long currentUserId);

    // 自动更新借阅状态（处理超期）
    void autoUpdateBorrowStatus();
}