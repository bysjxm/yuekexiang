package com.yue.bksbrwsle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 借阅记录实体类
 */

@Data
@TableName("borrow_record") // 表名
public class BorrowRecord implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化版本号

    @TableId(type = IdType.AUTO)
    private Long id; // 借阅记录ID

    @TableField("user_id")
    private Long userId; // 用户ID

    @TableField("book_id")
    private Long bookId; // 图书ID

    @TableField(value = "borrow_date", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime borrowDate; // 借阅日期

    @TableField("due_date")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate; // 应还日期

    @TableField("return_date")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime returnDate; // 归还日期

    @TableField("status")
    private Integer status; // 借阅状态(状态：0-借阅中，1-已归还，2-未归还，3-已超期)

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime; // 更新时间
}