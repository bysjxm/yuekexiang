package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BorrowCreateDTO;
import com.yue.bksbrwsle.dto.BorrowQueryReqDTO;
import com.yue.bksbrwsle.dto.BorrowUpdateDTO;
import com.yue.bksbrwsle.entity.Book;
import com.yue.bksbrwsle.entity.BorrowRecord;
import com.yue.bksbrwsle.enums.BorrowStatus;
import com.yue.bksbrwsle.mapper.BookMapper;
import com.yue.bksbrwsle.mapper.BorrowRecordMapper;
import com.yue.bksbrwsle.service.BorrowRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅记录服务实现类
 */

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper; // 用于操作借阅记录表

    @Autowired
    private BookMapper bookMapper; // 用于操作图书表

    // 借阅图书
    @Override
    @Transactional
    public Result borrowBook(BorrowCreateDTO borrowCreateDTO) {

        // 1.参数校验
        if (borrowCreateDTO.getDueDate().isBefore(LocalDateTime.now())) {
            return Result.paramError("应还日期不能早于当前时间");
        }

        // 2.检查借阅天数是否超过30天
        LocalDateTime borrowDate = LocalDateTime.now(); // 借阅日期为当前时间
        LocalDateTime dueDate = borrowCreateDTO.getDueDate();

        // 计算借阅天数
        long borrowDays = java.time.Duration.between(borrowDate, dueDate).toDays();
        if (borrowDays > 30) {
            return Result.paramError("借阅时间不能超过30天，当前选择天数为：" + borrowDays + "天");
        }
        if (borrowDays <= 0) {
            return Result.paramError("借阅天数必须大于0");
        }

        // 3.检查图书是否存在且状态正常、库存充足
        Book book = bookMapper.selectById(borrowCreateDTO.getBookId());
        if (book == null) {
            return Result.notFound("图书不存在");
        }
        if (book.getStatus() == 0) {
            return Result.error("图书已下架，无法借阅");
        }
        if (book.getStock() <= 0) {
            return Result.error("图书库存不足，无法借阅");
        }

        // 4.检查用户是否已有未归还的同一本书
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getUserId, borrowCreateDTO.getUserId())
                .eq(BorrowRecord::getBookId, borrowCreateDTO.getBookId())
                .in(BorrowRecord::getStatus, BorrowStatus.BORROWING.getCode(), BorrowStatus.OVERDUE.getCode());
        if (borrowRecordMapper.selectCount(wrapper) > 0) {
            return Result.error("您已有未归还的同一本书，请先归还后再借阅");
        }

        // 5.构建借阅记录
        BorrowRecord borrowRecord = new BorrowRecord();
        BeanUtils.copyProperties(borrowCreateDTO, borrowRecord);
        borrowRecord.setStatus(BorrowStatus.BORROWING.getCode());
        // 设置借阅日期为当前时间
        borrowRecord.setBorrowDate(borrowDate);

        // 6.保存借阅记录
        int rows = borrowRecordMapper.insert(borrowRecord);
        if (rows <= 0) {
            return Result.error("借阅失败");
        }

        // 7.更新图书库存和借阅次数
        Book updateBook = new Book();
        updateBook.setId(book.getId());
        updateBook.setStock(book.getStock() - 1);
        updateBook.setBorrowCount(book.getBorrowCount() + 1);
        bookMapper.updateById(updateBook);

        return Result.success("借阅成功，借阅天数为：" + borrowDays + "天");
    }

    // 归还图书
    @Override
    @Transactional
    public Result returnBook(Long borrowId) {
        
        // 1.查询借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            return Result.notFound("借阅记录不存在");
        }

        // 2.检查借阅记录状态
        if (borrowRecord.getStatus().equals(BorrowStatus.RETURNED.getCode())) {
            return Result.error("该图书已归还，无需重复操作");
        }

        // 3.查询图书信息
        Book book = bookMapper.selectById(borrowRecord.getBookId());
        if (book == null) {
            return Result.notFound("图书不存在");
        }

        // 4.更新借阅记录状态和归还日期
        BorrowRecord updateRecord = new BorrowRecord();
        updateRecord.setId(borrowRecord.getId());
        updateRecord.setReturnDate(LocalDateTime.now());
        updateRecord.setStatus(BorrowStatus.RETURNED.getCode());

        int rows = borrowRecordMapper.updateById(updateRecord);
        if (rows <= 0) {
            return Result.error("归还失败");
        }

        // 5.更新图书库存
        Book updateBook = new Book();
        updateBook.setId(book.getId());
        updateBook.setStock(book.getStock() + 1);
        bookMapper.updateById(updateBook);

        return Result.success("归还成功");
    }


    // 更新借阅记录（仅管理员）
    @Override
    @Transactional
    public Result updateBorrowRecord(BorrowUpdateDTO updateDTO) {

        // 1.查询借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(updateDTO.getId());
        if (borrowRecord == null) {
            return Result.notFound("借阅记录不存在");
        }

        // 2.如果更新应还日期，检查是否超过30天限制
        if (updateDTO.getDueDate() != null) {
            LocalDateTime borrowDate = borrowRecord.getBorrowDate();
            LocalDateTime newDueDate = updateDTO.getDueDate();

            // 计算新的借阅天数
            long borrowDays = java.time.Duration.between(borrowDate, newDueDate).toDays();
            if (borrowDays > 30) {
                return Result.paramError("借阅时间不能超过30天，当前设置天数为：" + borrowDays + "天");
            }
            if (borrowDays <= 0) {
                return Result.paramError("借阅天数必须大于0");
            }
        }

        // 3.构建更新对象
        BorrowRecord updateRecord = new BorrowRecord();
        updateRecord.setId(updateDTO.getId());

        if (updateDTO.getDueDate() != null) {
            updateRecord.setDueDate(updateDTO.getDueDate());
        }
        if (updateDTO.getReturnDate() != null) {
            updateRecord.setReturnDate(updateDTO.getReturnDate());
        }
        if (updateDTO.getStatus() != null) {
            updateRecord.setStatus(updateDTO.getStatus());
        }

        // 4.执行更新
        int rows = borrowRecordMapper.updateById(updateRecord);

        return rows > 0 ? Result.success("借阅记录更新成功") : Result.error("借阅记录更新失败");
    }

    // 根据ID获取借阅记录详情
    @Override
    public Result getBorrowRecordById(Long id) {
        
        // 1.参数校验
        if (id == null) {
            return Result.paramError("借阅记录ID不能为空");
        }

        // 2.查询借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(id);
        if (borrowRecord == null) {
            return Result.notFound("借阅记录不存在");
        }

        return Result.success("获取借阅记录详情成功", borrowRecord);
    }

    // 分页查询借阅记录列表（管理员）
    @Override
    public Result getBorrowRecordList(BorrowQueryReqDTO queryDTO) {
        
        // 1.创建分页对象
        Page<BorrowRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 2.构建查询条件
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        
        // 用户ID筛选
        wrapper.eq(queryDTO.getUserId() != null, BorrowRecord::getUserId, queryDTO.getUserId());

        // 图书ID筛选
        wrapper.eq(queryDTO.getBookId() != null, BorrowRecord::getBookId, queryDTO.getBookId());

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, BorrowRecord::getStatus, queryDTO.getStatus());

        // 时间范围查询 - 借阅日期范围
        if (queryDTO.getStartTime() != null && queryDTO.getEndTime() != null) { // 时间范围查询 - 起始日期和终止日期
            wrapper.between(BorrowRecord::getBorrowDate,
                    queryDTO.getStartTime().atStartOfDay(),
                    queryDTO.getEndTime().atTime(23, 59, 59));
        }
        else if (queryDTO.getStartTime() != null) { // 时间范围查询 - 起始日期
            wrapper.ge(BorrowRecord::getBorrowDate, queryDTO.getStartTime().atStartOfDay());
        }
        else if (queryDTO.getEndTime() != null) { // 时间范围查询 - 终止日期
            wrapper.le(BorrowRecord::getBorrowDate, queryDTO.getEndTime().atTime(23, 59, 59));
        }

        // 按创建时间降序
        wrapper.orderByDesc(BorrowRecord::getCreateTime);
        
        // 3.执行分页查询
        IPage<BorrowRecord> borrowPage = borrowRecordMapper.selectPage(page, wrapper);
        
        // 4.封装分页结果
        return PageUtils.wrapPageResult(borrowPage);
    }

    // 查询个人借阅记录
    @Override
    public Result getMyBorrowRecords(BorrowQueryReqDTO queryDTO, Long currentUserId) {
        
        // 1.创建分页对象
        Page<BorrowRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 2.构建查询条件（固定查询当前用户的记录）
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getUserId, currentUserId);
        
        // 图书ID筛选
        wrapper.eq(queryDTO.getBookId() != null, BorrowRecord::getBookId, queryDTO.getBookId());

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, BorrowRecord::getStatus, queryDTO.getStatus());

        // 时间范围查询 - 借阅日期范围
        if (queryDTO.getStartTime() != null && queryDTO.getEndTime() != null) { // 时间范围查询 - 起始日期和终止日期
            wrapper.between(BorrowRecord::getBorrowDate,
                    queryDTO.getStartTime().atStartOfDay(),
                    queryDTO.getEndTime().atTime(23, 59, 59));
        }
        else if (queryDTO.getStartTime() != null) { // 时间范围查询 - 起始日期
            wrapper.ge(BorrowRecord::getBorrowDate, queryDTO.getStartTime().atStartOfDay());
        }
        else if (queryDTO.getEndTime() != null) { // 时间范围查询 - 终止日期
            wrapper.le(BorrowRecord::getBorrowDate, queryDTO.getEndTime().atTime(23, 59, 59));
        }

        // 按创建时间降序
        wrapper.orderByDesc(BorrowRecord::getCreateTime);
        
        // 3.执行分页查询
        IPage<BorrowRecord> borrowPage = borrowRecordMapper.selectPage(page, wrapper);
        
        // 4.封装分页结果
        return PageUtils.wrapPageResult(borrowPage);
    }

    /**
     * 自动更新借阅状态（处理超期记录）
     * 每天凌晨1点自动执行
     */
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行
    @Override
    @Transactional
    public void autoUpdateBorrowStatus() {

        // 1.查询所有借阅中、已超过应还日期且还未归还的记录
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getStatus, BorrowStatus.BORROWING.getCode())  // 状态为借阅中
                .lt(BorrowRecord::getDueDate, LocalDateTime.now())              // 已超过应还日期
                .isNull(BorrowRecord::getReturnDate);                           // 归还日期为空（还未归还）

        List<BorrowRecord> overdueRecords = borrowRecordMapper.selectList(wrapper);

        // 2.批量更新状态为已超期
        for (BorrowRecord record : overdueRecords) {
            BorrowRecord updateRecord = new BorrowRecord();
            updateRecord.setId(record.getId());
            updateRecord.setStatus(BorrowStatus.OVERDUE.getCode());
            borrowRecordMapper.updateById(updateRecord);
        }

        // 3.记录日志
        if (!overdueRecords.isEmpty()) {
            System.out.println("[" + LocalDateTime.now() + "] 自动更新借阅状态：处理了 " + overdueRecords.size() + " 条超期借阅记录");
        } else {
            System.out.println("[" + LocalDateTime.now() + "] 自动更新借阅状态：未发现需要处理的超期记录");
        }
    }
}