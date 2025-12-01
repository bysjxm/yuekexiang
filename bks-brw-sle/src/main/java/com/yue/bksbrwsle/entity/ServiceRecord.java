package com.yue.bksbrwsle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客服记录实体类
 */

@Data
@TableName("service_record") // 表名
public class ServiceRecord implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化版本号

    @TableId(type = IdType.AUTO)
    private Long id; // 客服记录ID

    @TableField("user_id")
    private Long userId; // 用户ID

    @TableField("admin_id")
    private Long adminId; // 管理员ID

    @TableField("content")
    private String content; // 咨询内容

    @TableField("reply_content")
    private String replyContent; // 回复内容

    @TableField("status")
    private Integer status; // 状态(状态：0-未回复，1-已回复)

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime; // 更新时间
}