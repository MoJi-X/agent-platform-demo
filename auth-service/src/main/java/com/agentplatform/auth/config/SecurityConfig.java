package com.agentplatform.auth.config;

import com.agentplatform.auth.service.JwtTokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security配置类
 *
 * <p>配置Web安全设置，包括CSRF保护、会话管理、请求授权等。
 * 定义了无状态认证的安全过滤器链和密码编码器。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置安全过滤器链
     *
     * <p>配置HTTP安全设置，包括：
     * <ul>
     *   <li>禁用CSRF保护（适用于REST API）</li>
     *   <li>设置无状态会话管理</li>
     *   <li>配置请求授权规则</li>
     * </ul>
     * </p>
     *
     * @param http HttpSecurity对象，用于配置Web安全
     * @return 配置好的SecurityFilterChain
     * @throws Exception 配置过程中可能抛出的异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login", "/auth/refresh", "/auth/register").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    /**
     * 配置密码编码器
     *
     * <p>使用BCrypt算法对密码进行加密和验证。
     * BCrypt是一种强密码哈希函数，能够有效防止彩虹表攻击。</p>
     *
     * @return BCryptPasswordEncoder实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}