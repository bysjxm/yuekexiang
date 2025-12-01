package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCreateDTO;
import com.yue.bksbrwsle.dto.BookQueryReqDTO;
import com.yue.bksbrwsle.dto.BookUpdateDTO;
import com.yue.bksbrwsle.entity.Book;
import com.yue.bksbrwsle.mapper.BookMapper;
import com.yue.bksbrwsle.service.BookService;
import com.yue.bksbrwsle.util.FileUploadUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图书服务实现类
 */

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper; // 用于操作图书表

    @Autowired
    private FileUploadUtils fileUploadUtils; // 用于处理文件上传(图书封面)

    // 新增图书
    @Override
    public Result addBook(BookCreateDTO bookCreateDTO, MultipartFile coverFile) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）
        
        // 2.ISBN唯一性校验
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getIsbn, bookCreateDTO.getIsbn());
        if (bookMapper.selectCount(wrapper) > 0) {
            return Result.paramError("ISBN编号已存在，请勿重复添加");
        }

        // 3.处理封面文件上传
        String coverUrl = null;
        if (coverFile != null && !coverFile.isEmpty()) {
            coverUrl = fileUploadUtils.uploadFile(coverFile, "book");
        }
        
        // 4.构建图书对象
        Book book = new Book();
        BeanUtils.copyProperties(bookCreateDTO, book);

        // 5.设置封面URL
        book.setCoverUrl(coverUrl);

        // 6.默认值 借阅次数、销售次数、状态已在数据库字段中设置默认值
        
        // 7.保存图书
        int rows = bookMapper.insert(book);
        
        return rows > 0 ? Result.success("图书添加成功") : Result.error("图书添加失败");
    }

    // 更新图书信息
    @Override
    public Result updateBook(BookUpdateDTO bookUpdateDTO, MultipartFile coverFile) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.查询图书信息
        Book book1 = bookMapper.selectById(bookUpdateDTO.getId());
        
        // 3.ISBN唯一性校验（排除自身）
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getIsbn, bookUpdateDTO.getIsbn());
        wrapper.ne(Book::getId, bookUpdateDTO.getId());
        if (bookMapper.selectCount(wrapper) > 0) {
            return Result.paramError("ISBN编号已存在，请更换");
        }

        // 4.处理封面文件上传
        String coverUrl = book1.getCoverUrl(); // 保持原封面
        if (coverFile != null && !coverFile.isEmpty()) {
            // 上传新封面
            coverUrl = fileUploadUtils.uploadFile(coverFile, "book");
            // 这里可以添加删除旧封面文件的逻辑
        }
        
        // 5.构建更新对象
        Book book = new Book();
        BeanUtils.copyProperties(bookUpdateDTO, book);
        book.setCoverUrl(coverUrl);
        
        // 6.更新图书信息
        int rows = bookMapper.updateById(book);
        
        return rows > 0 ? Result.success("图书信息更新成功") : Result.error("图书信息更新失败");
    }

    // 删除图书
    @Override
    public Result deleteBook(Long id) {
        
        // 1.检查图书是否存在
        Book book1 = bookMapper.selectById(id);
        if (book1 == null) {
            return Result.notFound("图书不存在");
        }
        
        // 2.检查图书是否有关联数据（借阅记录、销售记录）
        // 后续添加关联数据检查逻辑，如果有关联数据则不允许删除
        
        // 3.删除图书
        int rows = bookMapper.deleteById(id);
        
        return rows > 0 ? Result.success("图书删除成功") : Result.error("图书删除失败");
    }

    // 根据ID获取图书详情
    @Override
    public Result getBookById(Long id) {
        
        // 1.参数校验
        if (id == null) {
            return Result.paramError("图书ID不能为空");
        }
        
        // 2.查询图书
        Book book1 = bookMapper.selectById(id);
        if (book1 == null) {
            return Result.notFound("图书不存在");
        }
        
        return Result.success("获取图书详情成功", book1);
    }

    // 分页查询图书列表
    @Override
    public Result getBookList(BookQueryReqDTO queryDTO) {
        
        // 1.创建分页对象
        Page<Book> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        // 图书名称模糊查询
        wrapper.like(StringUtils.hasText(queryDTO.getBookName()), Book::getBookName, queryDTO.getBookName());

        // ISBN精确查询
        wrapper.eq(StringUtils.hasText(queryDTO.getIsbn()), Book::getIsbn, queryDTO.getIsbn());

        // 作者模糊查询
        wrapper.like(StringUtils.hasText(queryDTO.getAuthor()), Book::getAuthor, queryDTO.getAuthor());

        // 分类ID筛选
        wrapper.eq(queryDTO.getCategoryId() != null, Book::getCategoryId, queryDTO.getCategoryId());

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, Book::getStatus, queryDTO.getStatus());

        // 按创建时间降序
        wrapper.orderByDesc(Book::getCreateTime);

        // 3.执行分页查询
        IPage<Book> bookPage = bookMapper.selectPage(page, wrapper);

        // 4.封装分页结果
        return PageUtils.wrapPageResult(bookPage);
    }

    // 更新图书状态（上架/下架）
    @Override
    public Result updateBookStatus(Long id, Integer status) {
        
        // 1.参数校验
        if (id == null) {
            return Result.paramError("图书ID不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            return Result.paramError("状态值无效（0-下架，1-上架）");
        }
        
        // 3.构建更新对象
        Book book = new Book();
        book.setId(id);
        book.setStatus(status);
        
        // 4.更新状态
        int rows = bookMapper.updateById(book);
        
        return rows > 0 ? Result.success("图书状态更新成功") : Result.error("图书状态更新失败");
    }
}