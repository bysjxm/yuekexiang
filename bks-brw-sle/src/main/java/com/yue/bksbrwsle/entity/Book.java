package com.yue.bksbrwsle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书实体类
 */

@Data
@TableName("book") // 表名
public class Book implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化版本号

    @TableId(type = IdType.AUTO)
    private Long id; // 图书ID

    @TableField("book_name")
    private String bookName; // 图书名称

    @TableField("isbn")
    private String isbn; // ISBN编号

    @TableField("author")
    private String author; // 作者

    @TableField("publisher")
    private String publisher; // 出版社

    @TableField("publish_date")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private LocalDate publishDate; // 出版日期

    @TableField("category_id")
    private Long categoryId; // 图书分类ID

    @TableField("price")
    private BigDecimal price; // 售价

    @TableField("stock")
    private Integer stock; // 库存

    @TableField("borrow_count")
    private Integer borrowCount; // 借阅数量

    @TableField("sale_count")
    private Integer saleCount; // 销售数量

    @TableField("status")
    private Integer status; // 图书状态(状态：0-下架，1-上架)

    @TableField("cover_url")
    private String coverUrl; // 图书封面URL

    @TableField("description")
    private String description; // 图书简介

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime; // 更新时间
}