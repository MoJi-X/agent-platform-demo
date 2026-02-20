package com.agentplatform.agent.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 智能体实体类
 *
 * <p>表示系统中的智能体（Agent）信息，包含智能体的基本信息、
 * 部署配置、运行状态、所属框架等核心属性。支持多种智能体框架，
 * 如LangChain、Dify等。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "agents")
@Data
public class Agent {
    /**
     * 智能体ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 智能体名称，必填字段
     */
    @Column(nullable = false)
    private String name;

    /**
     * 智能体描述信息
     */
    private String description;

    /**
     * 智能体服务端点URL
     */
    @Column(name = "endpoint_url")
    private String endpointUrl;

    /**
     * 健康检查URL
     */
    @Column(name = "health_check_url")
    private String healthCheckUrl;

    /**
     * 智能体框架类型（如：LangChain, Dify）
     */
    @Enumerated(EnumType.STRING)
    private AgentFramework framework;

    /**
     * 智能体当前状态
     */
    @Enumerated(EnumType.STRING)
    private AgentStatus status;

    /**
     * 智能体所有者ID
     */
    @Column(name = "owner_id")
    private Long ownerId;

    /**
     * 扩展元数据，JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json")
    private JsonNode metadata;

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