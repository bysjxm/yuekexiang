package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCategoryCreateDTO;
import com.yue.bksbrwsle.dto.BookCategoryQueryReqDTO;
import com.yue.bksbrwsle.dto.BookCategoryUpdateDTO;
import com.yue.bksbrwsle.service.BookCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 图书分类控制器
 */

@RestController
@RequestMapping("/api/category")
public class BookCategoryController {

    @Autowired
    private BookCategoryService bookCategoryService; // 用于调用图书分类的业务方法

    // 新增图书分类 - 仅管理员
    @PostMapping("/addCategory")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result addCategory(@Validated @RequestBody BookCategoryCreateDTO categoryCreateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookCategoryService.addCategory(categoryCreateDTO);
        // 3.返回结果
        return result;
    }

    // 更新图书分类 - 仅管理员
    @PutMapping("/updateCategory")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateCategory(@Validated @RequestBody BookCategoryUpdateDTO categoryUpdateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookCategoryService.updateCategory(categoryUpdateDTO);
        // 3.返回结果
        return result;
    }

    // 删除图书分类 - 仅管理员
    @DeleteMapping("/deleteCategory/{id}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result deleteCategory(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookCategoryService.deleteCategory(id);
        // 3.返回结果
        return result;
    }

    // 根据ID获取分类详情 - 所有登录用户
    @GetMapping("/getCategory/{id}")
    @YueKeXiangRequirePermission
    public Result getCategoryById(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookCategoryService.getCategoryById(id);
        // 3.返回结果
        return result;
    }

    // 分页查询分类列表 - 所有登录用户
    @GetMapping("/list")
    @YueKeXiangRequirePermission
    public Result getCategoryList(BookCategoryQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookCategoryService.getCategoryList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 获取所有分类列表（不分页） - 所有登录用户
    @GetMapping("/all")
    @YueKeXiangRequirePermission
    public Result getAllCategories() {
        // 1.调用业务
        Result result = bookCategoryService.getAllCategories();
        // 2.返回结果
        return result;
    }
}