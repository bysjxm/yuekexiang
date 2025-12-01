package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.BookCreateDTO;
import com.yue.bksbrwsle.dto.BookQueryReqDTO;
import com.yue.bksbrwsle.dto.BookUpdateDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图书服务接口
 */

public interface BookService {

    // 新增图书
    Result addBook(BookCreateDTO bookCreateDTO, MultipartFile coverFile);

    // 更新图书信息
    Result updateBook(BookUpdateDTO bookUpdateDTO,MultipartFile coverFile);

    // 删除图书
    Result deleteBook(Long id);

    // 根据ID获取图书详情
    Result getBookById(Long id);

    // 分页查询图书列表
    Result getBookList(BookQueryReqDTO queryDTO);

    // 更新图书状态（上架/下架）
    Result updateBookStatus(Long id, Integer status);
}