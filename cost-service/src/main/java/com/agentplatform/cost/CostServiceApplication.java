package com.agentplatform.cost;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 成本服务主应用程序类
 *
 * <p>该类是Spring Boot应用的入口点，负责启动成本管理服务。
 * 提供智能体使用成本的计算、记录和统计分析功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@SpringBootApplication
public class CostServiceApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        SpringApplication.run(CostServiceApplication.class, args);
    }
}