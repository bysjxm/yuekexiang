package com.yue.bksbrwsle.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */

@Data
@TableName("user") // 表名
public class User implements Serializable {

    private static final long serialVersionUID = 1L; // 序列化版本号

    @TableId(type = IdType.AUTO)
    private Long id; // 用户ID

    @TableField("username")
    private String username; // 用户名

    @TableField("password")
    private String password; // 密码

    @TableField("real_name")
    private String realName; // 真实姓名

    @TableField("avatar")
    private String avatar; // 头像

    @TableField("phone")
    private String phone; // 手机号

    @TableField("email")
    private String email; // 邮箱

    @TableField("role")
    private Integer role; // 角色(角色：0-普通用户，1-管理员)

    @TableField("status")
    private Integer status; // 状态(状态：0-禁用，1-正常)

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime; // 更新时间
}