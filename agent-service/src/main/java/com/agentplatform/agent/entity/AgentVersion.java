package com.agentplatform.agent.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 智能体版本实体类
 *
 * <p>表示智能体的版本信息，包含版本配置、提示词模板等。
 * 支持智能体的版本管理，可以保存和管理多个版本的配置。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "agent_versions")
@Data
public class AgentVersion {
    /**
     * 版本ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的智能体ID
     */
    @Column(name = "agent_id")
    private Long agentId;

    /**
     * 版本号，如v1.0.0
     */
    private String version;

    /**
     * 版本配置信息，JSON格式
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private JsonNode config;

    /**
     * 提示词模板，用于定义智能体的行为
     */
    @Column(name = "prompt_template", columnDefinition = "TEXT")
    private String promptTemplate;

    /**
     * 是否为活跃版本
     */
    @Column(name = "is_active")
    private Boolean isActive;

    /**
     * 创建时间，自动设置
     */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}