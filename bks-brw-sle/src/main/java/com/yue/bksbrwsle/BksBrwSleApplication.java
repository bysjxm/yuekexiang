package com.yue.bksbrwsle;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.yue.bksbrwsle.mapper") // 扫描系统mapper接口
@EnableScheduling  // 启用定时任务
@EnableAspectJAutoProxy // 启用AOP自动代理
public class BksBrwSleApplication {

    private static final Logger logger = LoggerFactory.getLogger(BksBrwSleApplication.class);

    public static void main(String[] args) {
        logger.info("正在启动 BksBrwSle 服务");
        SpringApplication.run(BksBrwSleApplication.class, args);
        logger.info("BksBrwSle 服务启动成功");
    }

}
