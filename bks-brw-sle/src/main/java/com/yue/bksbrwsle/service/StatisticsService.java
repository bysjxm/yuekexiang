package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookRankQueryReqDTO;
import com.yue.bksbrwsle.dto.CategoryStatsQueryReqDTO;
import com.yue.bksbrwsle.dto.StatisticsQueryReqDTO;

/**
 * 统计分析服务接口
 * 核心模块：图书借阅与销售对比数据分析
 */
public interface StatisticsService {

    /**
     * 获取借阅与销售总量对比
     * 核心对比：借阅总量 vs 销售总量
     */
    Result getBorrowSaleTotal(StatisticsQueryReqDTO queryDTO);

    /**
     * 获取借阅与销售趋势对比
     * 趋势分析：按时间维度展示借阅和销售的走势
     */
    Result getBorrowSaleTrend(StatisticsQueryReqDTO queryDTO);

    /**
     * 获取图书分类统计对比
     * 分类分析：各分类的借阅量和销售量对比
     */
    Result getCategoryStats(CategoryStatsQueryReqDTO queryDTO);

    /**
     * 获取热门图书排行
     * 热门分析：借阅排行TopN 或 销售排行TopN
     */
    Result getBookRank(BookRankQueryReqDTO queryDTO);

    /**
     * 获取个人借阅与购买统计
     * 个人分析：用户的个人数据统计
     */
    Result getPersonalStats(StatisticsQueryReqDTO queryDTO, Long userId);

    /**
     * 获取个人月度统计
     * 月度分析：用户月度借阅购买趋势
     */
    Result getPersonalMonthlyStats(Integer year, Integer month, Long userId);

    /**
     * 获取系统总体数据（仪表板）
     * 系统概览：关键指标汇总
     */
    Result getDashboardData();
}