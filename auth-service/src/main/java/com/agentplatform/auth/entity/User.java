package com.agentplatform.auth.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 用户实体类
 *
 * <p>表示系统中的用户账户信息，包含用户的基本资料、
 * 认证凭据、角色权限以及时间戳等信息。密码字段使用加密存储。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "users")
@Data
public class User {
    /**
     * 用户ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名，唯一标识符
     */
    @Column(unique = true, nullable = false)
    private String username;

    /**
     * 密码，加密存储
     */
    @Column(nullable = false)
    private String password;

    /**
     * 邮箱地址，唯一
     */
    @Column(unique = true, nullable = false)
    private String email;

    /**
     * 用户角色
     */
    @Enumerated(EnumType.STRING)
    private UserRole role;

    /**
     * 所属部门
     */
    private String department;

    /**
     * 创建时间，自动设置
     */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 最后更新时间，自动设置
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}