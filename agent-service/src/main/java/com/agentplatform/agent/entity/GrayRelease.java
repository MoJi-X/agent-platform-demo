package com.agentplatform.agent.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 灰度发布实体类
 *
 * <p>表示智能体版本的灰度发布信息，包含发布策略、配置参数、
 * 执行状态和时间范围等。支持按用户比例、地域、标签等策略进行灰度发布。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "gray_releases")
@Data
public class GrayRelease {
    /**
     * 灰度发布ID，主键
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
     * 关联的版本ID
     */
    @Column(name = "version_id")
    private Long versionId;

    /**
     * 灰度发布策略类型
     */
    @Enumerated(EnumType.STRING)
    private GrayReleaseStrategy strategy;

    /**
     * 策略配置参数，JSON格式
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "strategy_config", columnDefinition = "json")
    private JsonNode strategyConfig;

    /**
     * 灰度发布状态
     */
    @Enumerated(EnumType.STRING)
    private GrayReleaseStatus status;

    /**
     * 灰度发布开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 灰度发布结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;
}