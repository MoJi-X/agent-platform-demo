package com.agentplatform.auth.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 权限实体类
 *
 * <p>表示系统中的权限信息，用于细粒度的访问控制。
 * 每个权限包含唯一的权限代码、描述信息、相关资源和操作类型。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "permissions")
@Data
public class Permission {
    /**
     * 权限ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 权限代码，唯一标识符
     */
    @Column(unique = true, nullable = false)
    private String code;

    /**
     * 权限描述信息
     */
    private String description;

    /**
     * 相关资源
     */
    private String resource;

    /**
     * 操作类型（如：READ, WRITE, DELETE等）
     */
    private String action;

    /**
     * 创建时间，自动设置
     */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}