package com.agentplatform.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 认证服务主应用程序类
 *
 * <p>该类是Spring Boot应用的入口点，负责启动认证服务。
 * 提供用户认证、授权和JWT令牌管理功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@SpringBootApplication
public class AuthServiceApplication {

    /**
     * 应用程序主入口方法
     *
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}