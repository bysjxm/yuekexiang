package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCategoryCreateDTO;
import com.yue.bksbrwsle.dto.BookCategoryQueryReqDTO;
import com.yue.bksbrwsle.dto.BookCategoryUpdateDTO;

/**
 * 图书分类服务接口
 */

public interface BookCategoryService {

    // 新增图书分类
    Result addCategory(BookCategoryCreateDTO categoryCreateDTO);

    // 更新图书分类
    Result updateCategory(BookCategoryUpdateDTO categoryUpdateDTO);

    // 删除图书分类
    Result deleteCategory(Long id);

    // 根据ID获取分类详情
    Result getCategoryById(Long id);

    // 分页查询分类列表
    Result getCategoryList(BookCategoryQueryReqDTO queryDTO);

    // 获取所有分类列表（不分页，用于下拉选择）
    Result getAllCategories();
}