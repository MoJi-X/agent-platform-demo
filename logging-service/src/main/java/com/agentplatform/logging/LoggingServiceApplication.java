package com.agentplatform.logging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 日志服务主应用程序类
 *
 * <p>该类是Spring Boot应用的入口点，负责启动日志管理服务。
 * 提供智能体调用日志的收集、存储、查询和分析功能，
 * 支持分布式链路追踪和性能监控。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@SpringBootApplication
public class LoggingServiceApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        SpringApplication.run(LoggingServiceApplication.class, args);
    }
}