package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCreateDTO;
import com.yue.bksbrwsle.dto.BookQueryReqDTO;
import com.yue.bksbrwsle.dto.BookUpdateDTO;
import com.yue.bksbrwsle.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图书管理接口
 */

@RestController
@RequestMapping("/api/book")
public class BookController {

    @Autowired
    private BookService bookService; // 用于调用图书的业务方法

    // 新增图书 - 仅管理员
    @PostMapping("/addBook")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result addBook(@Validated @ModelAttribute BookCreateDTO bookCreateDTO, @RequestParam(value = "coverFile", required = false) MultipartFile coverFile) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.addBook(bookCreateDTO, coverFile);
        // 3.返回结果
        return result;
    }

    // 更新图书信息 - 仅管理员
    @PutMapping("/updateBook")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateBook(@Validated @ModelAttribute BookUpdateDTO bookUpdateDTO, @RequestParam(value = "coverFile", required = false) MultipartFile coverFile) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.updateBook(bookUpdateDTO, coverFile);
        // 3.返回结果
        return result;
    }

    // 删除图书 - 仅管理员
    @DeleteMapping("/deleteBook/{id}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result deleteBook(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.deleteBook(id);
        // 3.返回结果
        return result;
    }

    // 根据ID获取图书详情 - 所有登录用户
    @GetMapping("/getBook/{id}")
    @YueKeXiangRequirePermission
    public Result getBookById(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.getBookById(id);
        // 3.返回结果
        return result;
    }

    // 分页查询图书列表 - 所有登录用户
    @GetMapping("/list")
    @YueKeXiangRequirePermission
    public Result getBookList(BookQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.getBookList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 更新图书状态（上架/下架） - 仅管理员
    @PutMapping("/status/{id}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateBookStatus(@PathVariable Long id, @RequestParam Integer status) {
        // 1.接收参数
        // 2.调用业务
        Result result = bookService.updateBookStatus(id, status);
        // 3.返回结果
        return result;
    }
}