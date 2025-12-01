package com.yue.bksbrwsle.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时的填充策略
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 1. 填充创建时间和更新时间（所有表通用）
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());

        // 2. avatar字段设置默认值（仅当字段不存在或为空时）
        if (metaObject.hasGetter("avatar") && metaObject.getValue("avatar") == null) {
            this.strictInsertFill(metaObject, "avatar", String.class, "/upload/avatar/user.png");
        }

        // 3. 填充借阅日期（仅对borrow_record表）
        if (metaObject.hasGetter("borrowDate") && metaObject.getValue("borrowDate") == null) {
            this.strictInsertFill(metaObject, "borrowDate", LocalDateTime.class, LocalDateTime.now());
        }
    }

    /**
     * 更新时的填充策略
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        // 只更新更新时间（所有表通用）
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}