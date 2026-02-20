package com.agentplatform.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能体服务主应用程序类
 *
 * <p>该类是Spring Boot应用的入口点，负责启动智能体管理服务。
 * 提供智能体的创建、部署、版本管理、灰度发布等功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@SpringBootApplication
public class AgentServiceApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        SpringApplication.run(AgentServiceApplication.class, args);
    }
}