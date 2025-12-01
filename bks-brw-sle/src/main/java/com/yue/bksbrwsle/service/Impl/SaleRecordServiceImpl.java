package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.SaleCreateDTO;
import com.yue.bksbrwsle.dto.SaleQueryReqDTO;
import com.yue.bksbrwsle.dto.SaleUpdateDTO;
import com.yue.bksbrwsle.entity.Book;
import com.yue.bksbrwsle.entity.SaleRecord;
import com.yue.bksbrwsle.entity.User;
import com.yue.bksbrwsle.mapper.BookMapper;
import com.yue.bksbrwsle.mapper.SaleRecordMapper;
import com.yue.bksbrwsle.mapper.UserMapper;
import com.yue.bksbrwsle.service.SaleRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售记录服务实现类
 */

@Service
public class SaleRecordServiceImpl implements SaleRecordService {

    @Autowired
    private SaleRecordMapper saleRecordMapper; // 用于操作销售记录表

    @Autowired
    private BookMapper bookMapper; // 用于操作图书表

    @Autowired
    private UserMapper userMapper; // 用于操作用户表

    // 创建销售记录（购买图书）
    @Override
    @Transactional
    public Result createSaleRecord(SaleCreateDTO saleCreateDTO) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.检查用户是否存在且状态正常
        User user = userMapper.selectById(saleCreateDTO.getUserId());
        if (user == null) {
            return Result.notFound("用户不存在");
        }
        if (user.getStatus() == 0) {
            return Result.error("用户账号已被禁用，无法购买");
        }

        // 3.检查图书是否存在且状态正常、库存充足
        Book book = bookMapper.selectById(saleCreateDTO.getBookId());
        if (book == null) {
            return Result.notFound("图书不存在");
        }
        if (book.getStatus() == 0) {
            return Result.error("图书已下架，无法购买");
        }
        if (book.getStock() <= 0) {
            return Result.error("图书库存不足，无法购买");
        }

        // 4.构建销售记录
        SaleRecord saleRecord = new SaleRecord();
        BeanUtils.copyProperties(saleCreateDTO, saleRecord);
        saleRecord.setSaleDate(LocalDateTime.now());

        // 5.保存销售记录
        int rows = saleRecordMapper.insert(saleRecord);
        if (rows <= 0) {
            return Result.error("购买失败");
        }

        // 6.更新图书库存和销售次数
        Book updateBook = new Book();
        updateBook.setId(book.getId());
        updateBook.setStock(book.getStock() - 1); // 减少库存
        updateBook.setSaleCount(book.getSaleCount() + 1); // 增加销售次数
        bookMapper.updateById(updateBook);

        return Result.success("购买成功");
    }

    // 更新销售记录（仅管理员）
    @Override
    @Transactional
    public Result updateSaleRecord(SaleUpdateDTO updateDTO) {
        
        // 1.查询销售记录
        SaleRecord saleRecord = saleRecordMapper.selectById(updateDTO.getId());
        if (saleRecord == null) {
            return Result.notFound("销售记录不存在");
        }

        // 2.构建更新对象
        SaleRecord updateRecord = new SaleRecord();
        updateRecord.setId(updateDTO.getId());
        
        if (updateDTO.getUserId() != null) {
            updateRecord.setUserId(updateDTO.getUserId());
        }
        if (updateDTO.getBookId() != null) {
            updateRecord.setBookId(updateDTO.getBookId());
        }
        if (updateDTO.getSalePrice() != null) {
            updateRecord.setSalePrice(updateDTO.getSalePrice());
        }

        // 3.执行更新
        int rows = saleRecordMapper.updateById(updateRecord);
        
        return rows > 0 ? Result.success("销售记录更新成功") : Result.error("销售记录更新失败");
    }

    // 根据ID获取销售记录详情
    @Override
    public Result getSaleRecordById(Long id) {
        
        // 1.参数校验
        if (id == null) {
            return Result.paramError("销售记录ID不能为空");
        }

        // 2.查询销售记录
        SaleRecord saleRecord = saleRecordMapper.selectById(id);
        if (saleRecord == null) {
            return Result.notFound("销售记录不存在");
        }

        return Result.success("获取销售记录详情成功", saleRecord);
    }

    // 分页查询销售记录列表（管理员）
    @Override
    public Result getSaleRecordList(SaleQueryReqDTO queryDTO) {
        
        // 1.创建分页对象
        Page<SaleRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 2.构建查询条件
        LambdaQueryWrapper<SaleRecord> wrapper = new LambdaQueryWrapper<>();
        
        // 用户ID筛选
        wrapper.eq(queryDTO.getUserId() != null, SaleRecord::getUserId, queryDTO.getUserId());

        // 图书ID筛选
        wrapper.eq(queryDTO.getBookId() != null, SaleRecord::getBookId, queryDTO.getBookId());

        // 时间范围查询 - 销售日期范围
        if (queryDTO.getStartTime() != null && queryDTO.getEndTime() != null) { // 时间范围查询 - 起止日期和终止日期
            wrapper.between(SaleRecord::getSaleDate,
                    queryDTO.getStartTime().atStartOfDay(),
                    queryDTO.getEndTime().atTime(23, 59, 59));
        }
        else if (queryDTO.getStartTime() != null) { // 起始日期查询
            wrapper.ge(SaleRecord::getSaleDate, queryDTO.getStartTime().atStartOfDay());
        }
        else if (queryDTO.getEndTime() != null) { // 终止日期查询
            wrapper.le(SaleRecord::getSaleDate, queryDTO.getEndTime().atTime(23, 59, 59));
        }

        // 按销售日期降序
        wrapper.orderByDesc(SaleRecord::getSaleDate);
        
        // 3.执行分页查询
        IPage<SaleRecord> salePage = saleRecordMapper.selectPage(page, wrapper);
        
        // 4.封装分页结果
        return PageUtils.wrapPageResult(salePage);
    }

    // 查询个人购买记录
    @Override
    public Result getMyPurchaseRecords(SaleQueryReqDTO queryDTO, Long currentUserId) {
        
        // 1.创建分页对象
        Page<SaleRecord> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 2.构建查询条件（固定查询当前用户的记录）
        LambdaQueryWrapper<SaleRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleRecord::getUserId, currentUserId);
        
        // 图书ID筛选
        wrapper.eq(queryDTO.getBookId() != null, SaleRecord::getBookId, queryDTO.getBookId());

        // 时间范围查询 - 销售日期范围
        if (queryDTO.getStartTime() != null && queryDTO.getEndTime() != null) { // 时间范围查询 - 起止日期和终止日期
            wrapper.between(SaleRecord::getSaleDate,
                    queryDTO.getStartTime().atStartOfDay(),
                    queryDTO.getEndTime().atTime(23, 59, 59));
        }
        else if (queryDTO.getStartTime() != null) { // 起始日期查询
            wrapper.ge(SaleRecord::getSaleDate, queryDTO.getStartTime().atStartOfDay());
        }
        else if (queryDTO.getEndTime() != null) { // 终止日期查询
            wrapper.le(SaleRecord::getSaleDate, queryDTO.getEndTime().atTime(23, 59, 59));
        }

        // 按销售日期降序
        wrapper.orderByDesc(SaleRecord::getSaleDate);
        
        // 3.执行分页查询
        IPage<SaleRecord> salePage = saleRecordMapper.selectPage(page, wrapper);
        
        // 4.封装分页结果
        return PageUtils.wrapPageResult(salePage);
    }

    // 删除销售记录（仅管理员）
    @Override
    @Transactional
    public Result deleteSaleRecord(Long id) {
        
        // 1.检查销售记录是否存在
        SaleRecord saleRecord = saleRecordMapper.selectById(id);
        if (saleRecord == null) {
            return Result.notFound("销售记录不存在");
        }

        // 2.删除销售记录
        int rows = saleRecordMapper.deleteById(id);
        
        return rows > 0 ? Result.success("销售记录删除成功") : Result.error("销售记录删除失败");
    }
}