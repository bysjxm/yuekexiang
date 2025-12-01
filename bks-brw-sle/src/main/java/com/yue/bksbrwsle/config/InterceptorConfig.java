package com.yue.bksbrwsle.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 拦截器配置类
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Value("${upload.base-path}")
    private String uploadBasePath; // 上传文件基础路径

    @Autowired
    private AuthInterceptor authInterceptor; // 自定义认证拦截器

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 通用认证拦截器：拦截所有/api开头的请求，排除公开接口
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        // 1. 用户公开接口（无需登录）
                        "/api/user/login",          // 登录接口
                        "/api/user/register",       // 注册接口

                        // 3. 系统基础公开接口
                        "/error"                    // 错误页面接口
                );
    }

    // 静态资源映射：让前端能访问/upload/avatar下的默认头像和图书封面
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadBasePath + File.separator);
    }
}