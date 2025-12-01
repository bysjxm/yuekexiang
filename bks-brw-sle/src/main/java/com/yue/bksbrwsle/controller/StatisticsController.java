package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookRankQueryReqDTO;
import com.yue.bksbrwsle.dto.CategoryStatsQueryReqDTO;
import com.yue.bksbrwsle.dto.StatisticsQueryReqDTO;
import com.yue.bksbrwsle.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 统计分析控制器
 * 核心模块：提供图书借阅与销售对比数据的统计查询接口
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService; // 用于调用统计的业务方法

    /**
     * 获取借阅与销售总量对比数据（管理员）
     * 用途：首页总览，展示借阅和销售的总体规模对比
     */
    @PostMapping("/borrowSaleTotal")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getBorrowSaleTotal(@Validated @RequestBody StatisticsQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = statisticsService.getBorrowSaleTotal(queryDTO);
        // 3.返回结果
        return result;
    }

    /**
     * 获取借阅与销售趋势对比数据（管理员）
     * 用途：折线图展示，分析借阅和销售的走势变化
     */
    @PostMapping("/borrowSaleTrend")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getBorrowSaleTrend(@Validated @RequestBody StatisticsQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = statisticsService.getBorrowSaleTrend(queryDTO);
        // 3.返回结果
        return result;
    }

    /**
     * 获取图书分类统计对比数据（管理员）
     * 用途：饼图/柱状图展示，分析不同分类的借阅销售情况
     */
    @PostMapping("/categoryStats")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getCategoryStats(@Validated @RequestBody CategoryStatsQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = statisticsService.getCategoryStats(queryDTO);
        // 3.返回结果
        return result;
    }

    /**
     * 获取热门图书排行（管理员）
     * 用途：表格/柱状图展示，显示借阅或销售TopN的图书
     */
    @PostMapping("/bookRank")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getBookRank(@Validated @RequestBody BookRankQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = statisticsService.getBookRank(queryDTO);
        // 3.返回结果
        return result;
    }

    /**
     * 获取个人借阅与购买统计（普通用户）
     * 用途：个人中心展示，显示用户的借阅购买数据
     */
    @PostMapping("/personalStats")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result getPersonalStats(@Validated @RequestBody StatisticsQueryReqDTO queryDTO, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = statisticsService.getPersonalStats(queryDTO, currentUserId);
        // 3.返回结果
        return result;
    }

    /**
     * 获取个人月度统计（普通用户）
     * 用途：个人月度趋势分析
     */
    @GetMapping("/personalMonthly")
    @YueKeXiangRequirePermission(userOnly = true)
    public Result getPersonalMonthlyStats(@RequestParam Integer year, 
                                          @RequestParam(required = false) Integer month,
                                          HttpServletRequest request) {
        // 1.从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = statisticsService.getPersonalMonthlyStats(year, month, currentUserId);
        // 3.返回结果
        return result;
    }

    /**
     * 获取系统总体数据（管理员仪表板）
     * 用途：管理员首页仪表板，显示关键指标
     */
    @GetMapping("/dashboard")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getDashboardData() {
        // 1.调用业务
        Result result = statisticsService.getDashboardData();
        // 2.返回结果
        return result;
    }
}