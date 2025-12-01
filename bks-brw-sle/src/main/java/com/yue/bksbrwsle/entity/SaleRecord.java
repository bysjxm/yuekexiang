package com.yue.bksbrwsle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售记录实体类
 */

@Data
@TableName("sale_record") // 表名
public class SaleRecord implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化版本号

    @TableId(type = IdType.AUTO)
    private Long id; // 销售记录ID

    @TableField("user_id")
    private Long userId; // 用户ID

    @TableField("book_id")
    private Long bookId; // 图书ID

    @TableField(value = "sale_date", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime saleDate; // 销售日期(交易时间)

    @TableField("sale_price")
    private BigDecimal salePrice; // 销售价格

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime; // 更新时间
}