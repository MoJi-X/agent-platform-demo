package com.agentplatform.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 监控服务主应用程序类
 *
 * <p>该类是Spring Boot应用的入口点，负责启动监控告警服务。
 * 提供系统监控指标收集、告警规则管理、阈值检测等功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@SpringBootApplication
public class MonitorServiceApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        SpringApplication.run(MonitorServiceApplication.class, args);
    }
}