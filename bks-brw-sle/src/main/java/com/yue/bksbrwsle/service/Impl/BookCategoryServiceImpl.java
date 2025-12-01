package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCategoryCreateDTO;
import com.yue.bksbrwsle.dto.BookCategoryQueryReqDTO;
import com.yue.bksbrwsle.dto.BookCategoryUpdateDTO;
import com.yue.bksbrwsle.entity.Book;
import com.yue.bksbrwsle.entity.BookCategory;
import com.yue.bksbrwsle.mapper.BookCategoryMapper;
import com.yue.bksbrwsle.mapper.BookMapper;
import com.yue.bksbrwsle.service.BookCategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 图书分类服务实现类
 */

@Service
public class BookCategoryServiceImpl implements BookCategoryService {

    @Autowired
    private BookCategoryMapper bookCategoryMapper; // 用于操作图书分类表

    @Autowired
    private BookMapper bookMapper; // 用于操作图书表

    // 新增图书分类
    @Override
    public Result addCategory(BookCategoryCreateDTO categoryCreateDTO) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.分类名称唯一性校验
        LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCategory::getCategoryName, categoryCreateDTO.getCategoryName());
        if (bookCategoryMapper.selectCount(wrapper) > 0) {
            return Result.paramError("分类名称已存在，请更换");
        }

        // 3.构建分类对象
        BookCategory category = new BookCategory();
        BeanUtils.copyProperties(categoryCreateDTO, category);

        // 4.保存分类
        int rows = bookCategoryMapper.insert(category);

        return rows > 0 ? Result.success("图书分类添加成功") : Result.error("图书分类添加失败");
    }

    // 更新图书分类
    @Override
    public Result updateCategory(BookCategoryUpdateDTO categoryUpdateDTO) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.查询分类信息
        BookCategory category1 = bookCategoryMapper.selectById(categoryUpdateDTO.getId());
        if (category1 == null) {
            return Result.notFound("图书分类不存在");
        }

        // 3.分类名称唯一性校验（排除自身）
        LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCategory::getCategoryName, categoryUpdateDTO.getCategoryName());
        wrapper.ne(BookCategory::getId, categoryUpdateDTO.getId());
        if (bookCategoryMapper.selectCount(wrapper) > 0) {
            return Result.paramError("分类名称已存在，请更换");
        }

        // 4.构建更新对象
        BookCategory category = new BookCategory();
        BeanUtils.copyProperties(categoryUpdateDTO, category);

        // 5.更新分类信息
        int rows = bookCategoryMapper.updateById(category);

        return rows > 0 ? Result.success("图书分类更新成功") : Result.error("图书分类更新失败");
    }

    // 删除图书分类
    @Override
    public Result deleteCategory(Long id) {

        // 1.检查分类是否存在
        BookCategory category = bookCategoryMapper.selectById(id);
        if (category == null) {
            return Result.notFound("图书分类不存在");
        }

        // 2.检查分类是否被图书使用
        LambdaQueryWrapper<Book> bookWrapper = new LambdaQueryWrapper<>();
        bookWrapper.eq(Book::getCategoryId, id);
        if (bookMapper.selectCount(bookWrapper) > 0) {
            return Result.error("该分类下存在图书，无法删除");
        }

        // 3.删除分类
        int rows = bookCategoryMapper.deleteById(id);

        return rows > 0 ? Result.success("图书分类删除成功") : Result.error("图书分类删除失败");
    }

    // 根据ID获取分类详情
    @Override
    public Result getCategoryById(Long id) {

        // 1.参数校验
        if (id == null) {
            return Result.paramError("分类ID不能为空");
        }

        // 2.查询分类
        BookCategory category = bookCategoryMapper.selectById(id);
        if (category == null) {
            return Result.notFound("图书分类不存在");
        }

        return Result.success("获取分类详情成功", category);
    }

    // 分页查询分类列表
    @Override
    public Result getCategoryList(BookCategoryQueryReqDTO queryDTO) {

        // 1.创建分页对象
        Page<BookCategory> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<>();

        // 分类名称模糊查询
        wrapper.like(StringUtils.hasText(queryDTO.getCategoryName()), BookCategory::getCategoryName, queryDTO.getCategoryName());

        // 按创建时间降序
        wrapper.orderByDesc(BookCategory::getCreateTime);

        // 3.执行分页查询
        IPage<BookCategory> categoryPage = bookCategoryMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(categoryPage);
    }

    // 获取所有分类列表（不分页，用于下拉选择）
    @Override
    public Result getAllCategories() {

        // 1.构建查询条件
        LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<>();
        // 按创建时间降序
        wrapper.orderByDesc(BookCategory::getCreateTime);
        
        // 2.查询所有分类
        List<BookCategory> categories = bookCategoryMapper.selectList(wrapper);
        
        return Result.success("获取所有分类成功", categories);
    }
}