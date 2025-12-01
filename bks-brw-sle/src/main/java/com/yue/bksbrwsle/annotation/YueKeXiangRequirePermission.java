package com.yue.bksbrwsle.annotation;

import java.lang.annotation.*;

/**
 * 权限控制注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface YueKeXiangRequirePermission {

    /**
     * 需要的角色（默认所有角色都可访问）
     */
    int[] roles() default {0, 1}; // 0-普通用户，1-管理员

    /**
     * 权限描述
     */
    String value() default "";

    /**
     * 是否需要管理员权限（快捷方式）
     */
    boolean adminOnly() default false;

    /**
     * 是否需要普通用户权限（快捷方式）
     */
    boolean userOnly() default false;
}