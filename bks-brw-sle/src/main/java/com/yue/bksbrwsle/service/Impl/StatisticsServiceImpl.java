package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookRankQueryReqDTO;
import com.yue.bksbrwsle.dto.CategoryStatsQueryReqDTO;
import com.yue.bksbrwsle.dto.StatisticsQueryReqDTO;
import com.yue.bksbrwsle.entity.*;
import com.yue.bksbrwsle.mapper.*;
import com.yue.bksbrwsle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计分析服务实现类
 * 核心模块：实现图书借阅与销售对比数据的统计分析
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper; // 用于操作借阅记录表

    @Autowired
    private SaleRecordMapper saleRecordMapper; // 用于操作销售记录表

    @Autowired
    private BookMapper bookMapper; // 用于操作图书表

    @Autowired
    private BookCategoryMapper bookCategoryMapper; // 用于操作图书分类表

    @Autowired
    private UserMapper userMapper; // 用于操作用户表

    @Autowired
    private ServiceRecordMapper serviceRecordMapper; // 用于操作客服记录表

    // 日期格式化器
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    /**
     * 获取借阅与销售总量对比
     */
    @Override
    public Result getBorrowSaleTotal(StatisticsQueryReqDTO queryDTO) {
        // 1.参数校验和默认值设置
        if (queryDTO.getStartDate() == null) {
            queryDTO.setStartDate(LocalDate.now().minusMonths(1)); // 默认最近一个月
        }
        if (queryDTO.getEndDate() == null) {
            queryDTO.setEndDate(LocalDate.now());
        }

        // 2.查询借阅总量
        LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
        borrowWrapper.between(BorrowRecord::getCreateTime,
                queryDTO.getStartDate().atStartOfDay(),
                queryDTO.getEndDate().atTime(LocalTime.MAX));
        if (queryDTO.getCategoryId() != null) {
            // 需要关联图书表查询分类
            List<Book> books = bookMapper.selectList(
                    new LambdaQueryWrapper<Book>()
                            .eq(Book::getCategoryId, queryDTO.getCategoryId())
                            .select(Book::getId)
            );
            if (!books.isEmpty()) {
                List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                borrowWrapper.in(BorrowRecord::getBookId, bookIds);
            }
        }
        long borrowTotal = borrowRecordMapper.selectCount(borrowWrapper);

        // 3.查询销售总量
        LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.between(SaleRecord::getCreateTime,
                queryDTO.getStartDate().atStartOfDay(),
                queryDTO.getEndDate().atTime(LocalTime.MAX));
        if (queryDTO.getCategoryId() != null) {
            List<Book> books = bookMapper.selectList(
                    new LambdaQueryWrapper<Book>()
                            .eq(Book::getCategoryId, queryDTO.getCategoryId())
                            .select(Book::getId)
            );
            if (!books.isEmpty()) {
                List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                saleWrapper.in(SaleRecord::getBookId, bookIds);
            }
        }
        long saleTotal = saleRecordMapper.selectCount(saleWrapper);

        // 4.计算销售总额
        List<SaleRecord> saleRecords = saleRecordMapper.selectList(saleWrapper);
        BigDecimal saleAmount = saleRecords.stream()
                .map(SaleRecord::getSalePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5.封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("borrowTotal", borrowTotal);
        result.put("saleTotal", saleTotal);
        result.put("saleAmount", saleAmount);
        result.put("startDate", queryDTO.getStartDate());
        result.put("endDate", queryDTO.getEndDate());

        return Result.success("获取借阅销售总量对比成功", result);
    }

    /**
     * 获取借阅与销售趋势对比
     */
    @Override
    public Result getBorrowSaleTrend(StatisticsQueryReqDTO queryDTO) {
        // 1.参数校验和默认值设置
        if (queryDTO.getStartDate() == null) {
            queryDTO.setStartDate(LocalDate.now().minusMonths(6)); // 默认最近6个月
        }
        if (queryDTO.getEndDate() == null) {
            queryDTO.setEndDate(LocalDate.now());
        }

        // 2.根据时间类型生成时间标签
        List<String> timeLabels = new ArrayList<>();
        Map<String, Long> borrowTrendData = new LinkedHashMap<>();
        Map<String, Long> saleTrendData = new LinkedHashMap<>();

        LocalDate currentDate = queryDTO.getStartDate();
        while (!currentDate.isAfter(queryDTO.getEndDate())) {
            String timeLabel;
            LocalDateTime startOfPeriod;
            LocalDateTime endOfPeriod;

            if (queryDTO.getTimeType() == 1) { // 按日统计
                timeLabel = currentDate.format(DATE_FORMATTER);
                startOfPeriod = currentDate.atStartOfDay();
                endOfPeriod = currentDate.atTime(LocalTime.MAX);
                currentDate = currentDate.plusDays(1);
            } else if (queryDTO.getTimeType() == 2) { // 按周统计
                LocalDate endOfWeek = currentDate.plusDays(6 - currentDate.getDayOfWeek().getValue());
                if (endOfWeek.isAfter(queryDTO.getEndDate())) {
                    endOfWeek = queryDTO.getEndDate();
                }
                timeLabel = currentDate.format(DATE_FORMATTER) + "~" + endOfWeek.format(DATE_FORMATTER);
                startOfPeriod = currentDate.atStartOfDay();
                endOfPeriod = endOfWeek.atTime(LocalTime.MAX);
                currentDate = currentDate.plusWeeks(1);
            } else { // 按月统计
                YearMonth yearMonth = YearMonth.from(currentDate);
                timeLabel = yearMonth.format(MONTH_FORMATTER);
                startOfPeriod = yearMonth.atDay(1).atStartOfDay();
                endOfPeriod = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);
                currentDate = currentDate.plusMonths(1);
            }

            // 3.查询该时间段的借阅数量
            LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
            borrowWrapper.between(BorrowRecord::getCreateTime, startOfPeriod, endOfPeriod);
            if (queryDTO.getCategoryId() != null) {
                List<Book> books = bookMapper.selectList(
                        new LambdaQueryWrapper<Book>()
                                .eq(Book::getCategoryId, queryDTO.getCategoryId())
                                .select(Book::getId)
                );
                if (!books.isEmpty()) {
                    List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                    borrowWrapper.in(BorrowRecord::getBookId, bookIds);
                }
            }
            long borrowCount = borrowRecordMapper.selectCount(borrowWrapper);

            // 4.查询该时间段的销售数量
            LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
            saleWrapper.between(SaleRecord::getCreateTime, startOfPeriod, endOfPeriod);
            if (queryDTO.getCategoryId() != null) {
                List<Book> books = bookMapper.selectList(
                        new LambdaQueryWrapper<Book>()
                                .eq(Book::getCategoryId, queryDTO.getCategoryId())
                                .select(Book::getId)
                );
                if (!books.isEmpty()) {
                    List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                    saleWrapper.in(SaleRecord::getBookId, bookIds);
                }
            }
            long saleCount = saleRecordMapper.selectCount(saleWrapper);

            // 5.存储数据
            timeLabels.add(timeLabel);
            borrowTrendData.put(timeLabel, borrowCount);
            saleTrendData.put(timeLabel, saleCount);
        }

        // 6.封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("timeLabels", timeLabels);
        result.put("borrowTrend", new ArrayList<>(borrowTrendData.values()));
        result.put("saleTrend", new ArrayList<>(saleTrendData.values()));
        result.put("borrowTrendData", borrowTrendData);
        result.put("saleTrendData", saleTrendData);

        return Result.success("获取借阅销售趋势对比成功", result);
    }

    /**
     * 获取图书分类统计对比
     */
    @Override
    public Result getCategoryStats(CategoryStatsQueryReqDTO queryDTO) {
        // 1.参数校验和默认值设置
        if (queryDTO.getStartDate() == null) {
            queryDTO.setStartDate(LocalDate.now().minusMonths(3)); // 默认最近3个月
        }
        if (queryDTO.getEndDate() == null) {
            queryDTO.setEndDate(LocalDate.now());
        }

        // 2.查询所有分类
        List<BookCategory> categories = bookCategoryMapper.selectList(null);
        
        // 3.初始化结果列表
        List<Map<String, Object>> categoryStatsList = new ArrayList<>();
        long totalBorrowCount = 0;
        long totalSaleCount = 0;

        // 4.遍历每个分类，统计借阅和销售数据
        for (BookCategory category : categories) {
            Map<String, Object> categoryStat = new HashMap<>();
            
            // 4.1查询该分类下的图书ID列表
            List<Book> books = bookMapper.selectList(
                    new LambdaQueryWrapper<Book>()
                            .eq(Book::getCategoryId, category.getId())
                            .select(Book::getId)
            );
            
            if (!books.isEmpty()) {
                List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                
                // 4.2统计借阅数量
                LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
                borrowWrapper.in(BorrowRecord::getBookId, bookIds)
                        .between(BorrowRecord::getCreateTime,
                                queryDTO.getStartDate().atStartOfDay(),
                                queryDTO.getEndDate().atTime(LocalTime.MAX));
                long borrowCount = borrowRecordMapper.selectCount(borrowWrapper);
                
                // 4.3统计销售数量
                LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
                saleWrapper.in(SaleRecord::getBookId, bookIds)
                        .between(SaleRecord::getCreateTime,
                                queryDTO.getStartDate().atStartOfDay(),
                                queryDTO.getEndDate().atTime(LocalTime.MAX));
                long saleCount = saleRecordMapper.selectCount(saleWrapper);
                
                // 4.4计算销售金额
                List<SaleRecord> saleRecords = saleRecordMapper.selectList(saleWrapper);
                BigDecimal saleAmount = saleRecords.stream()
                        .map(SaleRecord::getSalePrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                // 4.5填充分类统计数据
                categoryStat.put("categoryId", category.getId());
                categoryStat.put("categoryName", category.getCategoryName());
                categoryStat.put("borrowCount", borrowCount);
                categoryStat.put("saleCount", saleCount);
                categoryStat.put("saleAmount", saleAmount);
                
                // 4.6累加总量
                totalBorrowCount += borrowCount;
                totalSaleCount += saleCount;
                
                categoryStatsList.add(categoryStat);
            } else {
                // 该分类下没有图书，填充零值
                categoryStat.put("categoryId", category.getId());
                categoryStat.put("categoryName", category.getCategoryName());
                categoryStat.put("borrowCount", 0);
                categoryStat.put("saleCount", 0);
                categoryStat.put("saleAmount", BigDecimal.ZERO);
                categoryStatsList.add(categoryStat);
            }
        }

        // 5.计算占比（避免除零）
        for (Map<String, Object> categoryStat : categoryStatsList) {
            // 安全转换：先获取Object，再转换为Number，然后获取long值
            Object borrowObj = categoryStat.get("borrowCount");
            Object saleObj = categoryStat.get("saleCount");

            long borrowCount = 0;
            long saleCount = 0;

            if (borrowObj instanceof Number) {
                borrowCount = ((Number) borrowObj).longValue();
            } else if (borrowObj != null) {
                // 尝试转换为long
                borrowCount = Long.parseLong(borrowObj.toString());
            }

            if (saleObj instanceof Number) {
                saleCount = ((Number) saleObj).longValue();
            } else if (saleObj != null) {
                // 尝试转换为long
                saleCount = Long.parseLong(saleObj.toString());
            }

            double borrowRatio = totalBorrowCount > 0 ?
                    (double) borrowCount / totalBorrowCount * 100 : 0;
            double saleRatio = totalSaleCount > 0 ?
                    (double) saleCount / totalSaleCount * 100 : 0;

            categoryStat.put("borrowRatio", String.format("%.2f%%", borrowRatio));
            categoryStat.put("saleRatio", String.format("%.2f%%", saleRatio));
        }

        // 6.按借阅数量降序排序
        categoryStatsList.sort((a, b) -> {
            Object borrowA = a.get("borrowCount");
            Object borrowB = b.get("borrowCount");

            long countA = 0;
            long countB = 0;

            if (borrowA instanceof Number) {
                countA = ((Number) borrowA).longValue();
            } else if (borrowA != null) {
                countA = Long.parseLong(borrowA.toString());
            }

            if (borrowB instanceof Number) {
                countB = ((Number) borrowB).longValue();
            } else if (borrowB != null) {
                countB = Long.parseLong(borrowB.toString());
            }

            return Long.compare(countB, countA);
        });

        // 7.封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("categoryStats", categoryStatsList);
        result.put("totalBorrowCount", totalBorrowCount);
        result.put("totalSaleCount", totalSaleCount);
        result.put("startDate", queryDTO.getStartDate());
        result.put("endDate", queryDTO.getEndDate());

        return Result.success("获取分类统计对比成功", result);
    }

    /**
     * 获取热门图书排行
     */
    @Override
    public Result getBookRank(BookRankQueryReqDTO queryDTO) {
        // 1.参数校验
        if (queryDTO.getLimit() <= 0 || queryDTO.getLimit() > 100) {
            queryDTO.setLimit(10); // 默认显示前10
        }

        // 2.构建查询条件
        LambdaQueryWrapper<Book> bookWrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getRankType() == 1) { // 借阅排行
            bookWrapper.orderByDesc(Book::getBorrowCount);
        } else { // 销售排行
            bookWrapper.orderByDesc(Book::getSaleCount);
        }
        
        bookWrapper.last("LIMIT " + queryDTO.getLimit());
        
        // 3.查询图书列表
        List<Book> books = bookMapper.selectList(bookWrapper);
        
        // 4.如果指定了时间范围，需要重新计算真实数据
        if (queryDTO.getStartDate() != null && queryDTO.getEndDate() != null) {
            List<Map<String, Object>> rankList = new ArrayList<>();
            
            for (Book book : books) {
                Map<String, Object> rankItem = new HashMap<>();
                rankItem.put("bookId", book.getId());
                rankItem.put("bookName", book.getBookName());
                rankItem.put("author", book.getAuthor());
                rankItem.put("categoryId", book.getCategoryId());
                rankItem.put("coverUrl", book.getCoverUrl());
                
                // 查询分类名称
                BookCategory category = bookCategoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    rankItem.put("categoryName", category.getCategoryName());
                }
                
                // 查询指定时间范围内的真实数据
                if (queryDTO.getRankType() == 1) {
                    // 借阅数量
                    LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
                    borrowWrapper.eq(BorrowRecord::getBookId, book.getId())
                            .between(BorrowRecord::getCreateTime,
                                    queryDTO.getStartDate().atStartOfDay(),
                                    queryDTO.getEndDate().atTime(LocalTime.MAX));
                    long borrowCount = borrowRecordMapper.selectCount(borrowWrapper);
                    rankItem.put("count", borrowCount);
                } else {
                    // 销售数量
                    LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
                    saleWrapper.eq(SaleRecord::getBookId, book.getId())
                            .between(SaleRecord::getCreateTime,
                                    queryDTO.getStartDate().atStartOfDay(),
                                    queryDTO.getEndDate().atTime(LocalTime.MAX));
                    long saleCount = saleRecordMapper.selectCount(saleWrapper);
                    rankItem.put("count", saleCount);
                }
                
                rankList.add(rankItem);
            }
            
            // 按实际数量重新排序
            rankList.sort((a, b) -> Long.compare((long) b.get("count"), (long) a.get("count")));
            
            return Result.success("获取热门图书排行成功", rankList);
        } else {
            // 5.直接使用图书表中的累计数据
            List<Map<String, Object>> rankList = books.stream().map(book -> {
                Map<String, Object> rankItem = new HashMap<>();
                rankItem.put("bookId", book.getId());
                rankItem.put("bookName", book.getBookName());
                rankItem.put("author", book.getAuthor());
                rankItem.put("categoryId", book.getCategoryId());
                rankItem.put("coverUrl", book.getCoverUrl());
                rankItem.put("count", queryDTO.getRankType() == 1 ? 
                        book.getBorrowCount() : book.getSaleCount());
                
                // 查询分类名称
                BookCategory category = bookCategoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    rankItem.put("categoryName", category.getCategoryName());
                }
                
                return rankItem;
            }).collect(Collectors.toList());
            
            return Result.success("获取热门图书排行成功", rankList);
        }
    }

    /**
     * 获取个人借阅与购买统计
     */
    @Override
    public Result getPersonalStats(StatisticsQueryReqDTO queryDTO, Long userId) {
        // 1.参数校验和默认值设置
        if (queryDTO.getStartDate() == null) {
            queryDTO.setStartDate(LocalDate.now().minusMonths(6)); // 默认最近6个月
        }
        if (queryDTO.getEndDate() == null) {
            queryDTO.setEndDate(LocalDate.now());
        }

        // 2.查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.notFound("用户不存在");
        }

        // 3.查询个人借阅统计
        LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
        borrowWrapper.eq(BorrowRecord::getUserId, userId)
                .between(BorrowRecord::getCreateTime,
                        queryDTO.getStartDate().atStartOfDay(),
                        queryDTO.getEndDate().atTime(LocalTime.MAX));
        
        long borrowTotal = borrowRecordMapper.selectCount(borrowWrapper);
        
        // 按状态统计借阅
        Map<Integer, Long> borrowStatusStats = new HashMap<>();
        for (int status = 0; status <= 3; status++) {
            LambdaQueryWrapper<BorrowRecord> statusWrapper = new LambdaQueryWrapper<>();
            statusWrapper.eq(BorrowRecord::getUserId, userId)
                    .eq(BorrowRecord::getStatus, status)
                    .between(BorrowRecord::getCreateTime,
                            queryDTO.getStartDate().atStartOfDay(),
                            queryDTO.getEndDate().atTime(LocalTime.MAX));
            long count = borrowRecordMapper.selectCount(statusWrapper);
            borrowStatusStats.put(status, count);
        }

        // 4.查询个人购买统计
        LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.eq(SaleRecord::getUserId, userId)
                .between(SaleRecord::getCreateTime,
                        queryDTO.getStartDate().atStartOfDay(),
                        queryDTO.getEndDate().atTime(LocalTime.MAX));
        
        long saleTotal = saleRecordMapper.selectCount(saleWrapper);
        
        // 查询购买金额
        List<SaleRecord> saleRecords = saleRecordMapper.selectList(saleWrapper);
        BigDecimal purchaseAmount = saleRecords.stream()
                .map(SaleRecord::getSalePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5.查询个人借阅最多的分类
        LambdaQueryWrapper<BorrowRecord> categoryBorrowWrapper = new LambdaQueryWrapper<>();
        categoryBorrowWrapper.eq(BorrowRecord::getUserId, userId)
                .between(BorrowRecord::getCreateTime,
                        queryDTO.getStartDate().atStartOfDay(),
                        queryDTO.getEndDate().atTime(LocalTime.MAX));
        
        List<BorrowRecord> borrowRecords = borrowRecordMapper.selectList(categoryBorrowWrapper);
        Map<Long, Long> categoryBorrowCount = new HashMap<>();
        
        for (BorrowRecord record : borrowRecords) {
            Book book = bookMapper.selectById(record.getBookId());
            if (book != null) {
                Long categoryId = book.getCategoryId();
                categoryBorrowCount.put(categoryId, 
                        categoryBorrowCount.getOrDefault(categoryId, 0L) + 1);
            }
        }
        
        // 找出借阅最多的分类
        Long favoriteCategoryId = null;
        long maxBorrowCount = 0;
        for (Map.Entry<Long, Long> entry : categoryBorrowCount.entrySet()) {
            if (entry.getValue() > maxBorrowCount) {
                maxBorrowCount = entry.getValue();
                favoriteCategoryId = entry.getKey();
            }
        }
        
        String favoriteCategoryName = null;
        if (favoriteCategoryId != null) {
            BookCategory category = bookCategoryMapper.selectById(favoriteCategoryId);
            if (category != null) {
                favoriteCategoryName = category.getCategoryName();
            }
        }

        // 6.查询最近借阅记录
        LambdaQueryWrapper<BorrowRecord> recentBorrowWrapper = new LambdaQueryWrapper<>();
        recentBorrowWrapper.eq(BorrowRecord::getUserId, userId)
                .orderByDesc(BorrowRecord::getCreateTime)
                .last("LIMIT 5");
        List<BorrowRecord> recentBorrows = borrowRecordMapper.selectList(recentBorrowWrapper);

        // 7.查询最近购买记录
        LambdaQueryWrapper<SaleRecord> recentSaleWrapper = new LambdaQueryWrapper<>();
        recentSaleWrapper.eq(SaleRecord::getUserId, userId)
                .orderByDesc(SaleRecord::getCreateTime)
                .last("LIMIT 5");
        List<SaleRecord> recentSales = saleRecordMapper.selectList(recentSaleWrapper);

        // 8.封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("username", user.getUsername());
        result.put("borrowTotal", borrowTotal);
        result.put("borrowStatusStats", borrowStatusStats);
        result.put("saleTotal", saleTotal);
        result.put("purchaseAmount", purchaseAmount);
        result.put("favoriteCategoryId", favoriteCategoryId);
        result.put("favoriteCategoryName", favoriteCategoryName);
        result.put("recentBorrows", recentBorrows);
        result.put("recentSales", recentSales);
        result.put("startDate", queryDTO.getStartDate());
        result.put("endDate", queryDTO.getEndDate());

        return Result.success("获取个人统计成功", result);
    }

    /**
     * 获取个人月度统计
     */
    @Override
    public Result getPersonalMonthlyStats(Integer year, Integer month, Long userId) {
        // 1.参数校验
        if (year == null || year < 2000 || year > LocalDate.now().getYear() + 1) {
            return Result.paramError("年份参数无效");
        }

        // 2.构建时间范围
        YearMonth yearMonth;
        if (month == null) {
            // 查询全年数据
            yearMonth = YearMonth.of(year, 1);
        } else {
            if (month < 1 || month > 12) {
                return Result.paramError("月份参数无效");
            }
            yearMonth = YearMonth.of(year, month);
        }

        // 3.初始化结果数据
        List<Map<String, Object>> monthlyStats = new ArrayList<>();
        
        if (month == null) {
            // 全年每月统计
            for (int m = 1; m <= 12; m++) {
                YearMonth currentMonth = YearMonth.of(year, m);
                Map<String, Object> monthStat = calculatePersonalMonthStats(currentMonth, userId);
                monthlyStats.add(monthStat);
            }
        } else {
            // 单月统计
            Map<String, Object> monthStat = calculatePersonalMonthStats(yearMonth, userId);
            monthlyStats.add(monthStat);
        }

        // 4.汇总全年数据（如果查询全年）
        Map<String, Object> summary = new HashMap<>();
        if (month == null) {
            long totalBorrow = monthlyStats.stream()
                    .mapToLong(stat -> (long) stat.get("borrowCount"))
                    .sum();
            long totalPurchase = monthlyStats.stream()
                    .mapToLong(stat -> (long) stat.get("purchaseCount"))
                    .sum();
            BigDecimal totalAmount = monthlyStats.stream()
                    .map(stat -> (BigDecimal) stat.get("purchaseAmount"))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            summary.put("totalBorrow", totalBorrow);
            summary.put("totalPurchase", totalPurchase);
            summary.put("totalAmount", totalAmount);
            summary.put("averageBorrow", totalBorrow / 12.0);
            summary.put("averagePurchase", totalPurchase / 12.0);
        }

        // 5.封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("year", year);
        result.put("month", month);
        result.put("monthlyStats", monthlyStats);
        result.put("summary", summary);

        return Result.success("获取个人月度统计成功", result);
    }

    /**
     * 计算个人月度统计的辅助方法
     */
    private Map<String, Object> calculatePersonalMonthStats(YearMonth yearMonth, Long userId) {
        Map<String, Object> monthStat = new HashMap<>();
        
        // 月度时间范围
        LocalDateTime monthStart = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);
        
        // 月度借阅统计
        LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
        borrowWrapper.eq(BorrowRecord::getUserId, userId)
                .between(BorrowRecord::getCreateTime, monthStart, monthEnd);
        
        long borrowCount = borrowRecordMapper.selectCount(borrowWrapper);
        
        // 按状态统计
        List<BorrowRecord> borrowRecords = borrowRecordMapper.selectList(borrowWrapper);
        Map<Integer, Long> borrowStatusCount = new HashMap<>();
        for (BorrowRecord record : borrowRecords) {
            Integer status = record.getStatus();
            borrowStatusCount.put(status, borrowStatusCount.getOrDefault(status, 0L) + 1);
        }
        
        // 月度购买统计
        LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.eq(SaleRecord::getUserId, userId)
                .between(SaleRecord::getCreateTime, monthStart, monthEnd);
        
        long purchaseCount = saleRecordMapper.selectCount(saleWrapper);
        
        // 月度购买金额
        List<SaleRecord> saleRecords = saleRecordMapper.selectList(saleWrapper);
        BigDecimal purchaseAmount = saleRecords.stream()
                .map(SaleRecord::getSalePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 填充分类喜好
        Map<Long, Long> categoryCount = new HashMap<>();
        for (BorrowRecord record : borrowRecords) {
            Book book = bookMapper.selectById(record.getBookId());
            if (book != null) {
                Long categoryId = book.getCategoryId();
                categoryCount.put(categoryId, categoryCount.getOrDefault(categoryId, 0L) + 1);
            }
        }
        
        // 找出最喜欢的分类
        Long favoriteCategoryId = null;
        long maxCount = 0;
        for (Map.Entry<Long, Long> entry : categoryCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                favoriteCategoryId = entry.getKey();
            }
        }
        
        String favoriteCategoryName = null;
        if (favoriteCategoryId != null) {
            BookCategory category = bookCategoryMapper.selectById(favoriteCategoryId);
            if (category != null) {
                favoriteCategoryName = category.getCategoryName();
            }
        }
        
        monthStat.put("yearMonth", yearMonth.format(MONTH_FORMATTER));
        monthStat.put("borrowCount", borrowCount);
        monthStat.put("borrowStatusCount", borrowStatusCount);
        monthStat.put("purchaseCount", purchaseCount);
        monthStat.put("purchaseAmount", purchaseAmount);
        monthStat.put("favoriteCategoryId", favoriteCategoryId);
        monthStat.put("favoriteCategoryName", favoriteCategoryName);
        
        return monthStat;
    }

    /**
     * 获取系统总体数据（仪表板）
     */
    @Override
    public Result getDashboardData() {
        // 1.用户统计
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        long totalUsers = userMapper.selectCount(userWrapper);
        
        LambdaQueryWrapper<User> activeUserWrapper = new LambdaQueryWrapper<>();
        activeUserWrapper.eq(User::getStatus, 1);
        long activeUsers = userMapper.selectCount(activeUserWrapper);
        
        // 今日新增用户
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<User> todayUserWrapper = new LambdaQueryWrapper<>();
        todayUserWrapper.between(User::getCreateTime,
                today.atStartOfDay(), today.atTime(LocalTime.MAX));
        long todayNewUsers = userMapper.selectCount(todayUserWrapper);

        // 2.图书统计
        LambdaQueryWrapper<Book> bookWrapper = new LambdaQueryWrapper<>();
        long totalBooks = bookMapper.selectCount(bookWrapper);
        
        LambdaQueryWrapper<Book> onSaleBookWrapper = new LambdaQueryWrapper<>();
        onSaleBookWrapper.eq(Book::getStatus, 1);
        long onSaleBooks = bookMapper.selectCount(onSaleBookWrapper);
        
        // 库存统计
        List<Book> books = bookMapper.selectList(null);
        long totalStock = books.stream().mapToLong(Book::getStock).sum();
        long outOfStockBooks = books.stream().filter(book -> book.getStock() == 0).count();

        // 3.借阅统计
        LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
        long totalBorrows = borrowRecordMapper.selectCount(borrowWrapper);
        
        // 今日借阅
        LambdaQueryWrapper<BorrowRecord> todayBorrowWrapper = new LambdaQueryWrapper<>();
        todayBorrowWrapper.between(BorrowRecord::getCreateTime,
                today.atStartOfDay(), today.atTime(LocalTime.MAX));
        long todayBorrows = borrowRecordMapper.selectCount(todayBorrowWrapper);
        
        // 待归还借阅
        LambdaQueryWrapper<BorrowRecord> pendingBorrowWrapper = new LambdaQueryWrapper<>();
        pendingBorrowWrapper.in(BorrowRecord::getStatus, 0, 3); // 借阅中或已超期
        long pendingReturns = borrowRecordMapper.selectCount(pendingBorrowWrapper);
        
        // 超期借阅
        LambdaQueryWrapper<BorrowRecord> overdueBorrowWrapper = new LambdaQueryWrapper<>();
        overdueBorrowWrapper.eq(BorrowRecord::getStatus, 3); // 已超期
        long overdueBorrows = borrowRecordMapper.selectCount(overdueBorrowWrapper);

        // 4.销售统计
        LambdaQueryWrapper<SaleRecord> saleWrapper = new LambdaQueryWrapper<>();
        long totalSales = saleRecordMapper.selectCount(saleWrapper);
        
        // 今日销售
        LambdaQueryWrapper<SaleRecord> todaySaleWrapper = new LambdaQueryWrapper<>();
        todaySaleWrapper.between(SaleRecord::getCreateTime,
                today.atStartOfDay(), today.atTime(LocalTime.MAX));
        long todaySales = saleRecordMapper.selectCount(todaySaleWrapper);
        
        // 销售总额
        List<SaleRecord> allSales = saleRecordMapper.selectList(null);
        BigDecimal totalSaleAmount = allSales.stream()
                .map(SaleRecord::getSalePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 今日销售额
        List<SaleRecord> todaySalesList = saleRecordMapper.selectList(todaySaleWrapper);
        BigDecimal todaySaleAmount = todaySalesList.stream()
                .map(SaleRecord::getSalePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5.客服统计
        LambdaQueryWrapper<ServiceRecord> serviceWrapper = new LambdaQueryWrapper<>();
        long totalServices = serviceRecordMapper.selectCount(serviceWrapper);
        
        LambdaQueryWrapper<ServiceRecord> pendingServiceWrapper = new LambdaQueryWrapper<>();
        pendingServiceWrapper.eq(ServiceRecord::getStatus, 0); // 未回复
        long pendingServices = serviceRecordMapper.selectCount(pendingServiceWrapper);

        // 6.最近7天趋势数据
        List<String> last7DaysLabels = new ArrayList<>();
        List<Long> last7DaysBorrows = new ArrayList<>();
        List<Long> last7DaysSales = new ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String label = date.format(DATE_FORMATTER);
            last7DaysLabels.add(label);
            
            // 当日借阅
            LambdaQueryWrapper<BorrowRecord> dayBorrowWrapper = new LambdaQueryWrapper<>();
            dayBorrowWrapper.between(BorrowRecord::getCreateTime,
                    date.atStartOfDay(), date.atTime(LocalTime.MAX));
            long dayBorrows = borrowRecordMapper.selectCount(dayBorrowWrapper);
            last7DaysBorrows.add(dayBorrows);
            
            // 当日销售
            LambdaQueryWrapper<SaleRecord> daySaleWrapper = new LambdaQueryWrapper<>();
            daySaleWrapper.between(SaleRecord::getCreateTime,
                    date.atStartOfDay(), date.atTime(LocalTime.MAX));
            long daySales = saleRecordMapper.selectCount(daySaleWrapper);
            last7DaysSales.add(daySales);
        }

        // 7.热门分类（借阅Top5）
        List<BookCategory> allCategories = bookCategoryMapper.selectList(null);
        List<Map<String, Object>> popularCategories = new ArrayList<>();
        
        for (BookCategory category : allCategories) {
            // 查询该分类下的图书
            List<Book> categoryBooks = bookMapper.selectList(
                    new LambdaQueryWrapper<Book>()
                            .eq(Book::getCategoryId, category.getId())
                            .select(Book::getId)
            );
            
            if (!categoryBooks.isEmpty()) {
                List<Long> bookIds = categoryBooks.stream().map(Book::getId).collect(Collectors.toList());
                
                // 统计借阅次数
                LambdaQueryWrapper<BorrowRecord> categoryBorrowWrapper = new LambdaQueryWrapper<>();
                categoryBorrowWrapper.in(BorrowRecord::getBookId, bookIds);
                long borrowCount = borrowRecordMapper.selectCount(categoryBorrowWrapper);
                
                // 统计销售次数
                LambdaQueryWrapper<SaleRecord> categorySaleWrapper = new LambdaQueryWrapper<>();
                categorySaleWrapper.in(SaleRecord::getBookId, bookIds);
                long saleCount = saleRecordMapper.selectCount(categorySaleWrapper);
                
                Map<String, Object> categoryStat = new HashMap<>();
                categoryStat.put("categoryId", category.getId());
                categoryStat.put("categoryName", category.getCategoryName());
                categoryStat.put("borrowCount", borrowCount);
                categoryStat.put("saleCount", saleCount);
                
                popularCategories.add(categoryStat);
            }
        }
        
        // 按借阅数量排序，取Top5
        popularCategories.sort((a, b) -> 
                Long.compare((long) b.get("borrowCount"), (long) a.get("borrowCount")));
        if (popularCategories.size() > 5) {
            popularCategories = popularCategories.subList(0, 5);
        }

        // 8.封装仪表板数据
        Map<String, Object> dashboardData = new HashMap<>();
        
        // 用户统计
        Map<String, Object> userStats = new HashMap<>();
        userStats.put("totalUsers", totalUsers);
        userStats.put("activeUsers", activeUsers);
        userStats.put("todayNewUsers", todayNewUsers);
        dashboardData.put("userStats", userStats);
        
        // 图书统计
        Map<String, Object> bookStats = new HashMap<>();
        bookStats.put("totalBooks", totalBooks);
        bookStats.put("onSaleBooks", onSaleBooks);
        bookStats.put("totalStock", totalStock);
        bookStats.put("outOfStockBooks", outOfStockBooks);
        dashboardData.put("bookStats", bookStats);
        
        // 借阅统计
        Map<String, Object> borrowStats = new HashMap<>();
        borrowStats.put("totalBorrows", totalBorrows);
        borrowStats.put("todayBorrows", todayBorrows);
        borrowStats.put("pendingReturns", pendingReturns);
        borrowStats.put("overdueBorrows", overdueBorrows);
        dashboardData.put("borrowStats", borrowStats);
        
        // 销售统计
        Map<String, Object> saleStats = new HashMap<>();
        saleStats.put("totalSales", totalSales);
        saleStats.put("todaySales", todaySales);
        saleStats.put("totalSaleAmount", totalSaleAmount);
        saleStats.put("todaySaleAmount", todaySaleAmount);
        dashboardData.put("saleStats", saleStats);
        
        // 客服统计
        Map<String, Object> serviceStats = new HashMap<>();
        serviceStats.put("totalServices", totalServices);
        serviceStats.put("pendingServices", pendingServices);
        dashboardData.put("serviceStats", serviceStats);
        
        // 趋势数据
        Map<String, Object> trendStats = new HashMap<>();
        trendStats.put("last7DaysLabels", last7DaysLabels);
        trendStats.put("last7DaysBorrows", last7DaysBorrows);
        trendStats.put("last7DaysSales", last7DaysSales);
        dashboardData.put("trendStats", trendStats);
        
        // 热门分类
        dashboardData.put("popularCategories", popularCategories);
        
        // 计算借阅销售比例
        double borrowSaleRatio = totalSales > 0 ? 
                (double) totalBorrows / totalSales : 0;
        dashboardData.put("borrowSaleRatio", String.format("%.2f", borrowSaleRatio));

        return Result.success("获取仪表板数据成功", dashboardData);
    }

}