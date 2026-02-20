package com.agentplatform.monitor.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 告警规则实体类
 *
 * <p>表示监控告警系统中的告警规则配置，定义了监控指标、
 * 阈值条件、触发操作等告警逻辑。支持全局规则和针对特定智能体的规则。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "alert_rules")
@Data
public class AlertRule {
    /**
     * 告警规则ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 规则名称，必填字段
     */
    @Column(nullable = false)
    private String name;

    /**
     * 关联的智能体ID，null表示全局规则
     */
    @Column(name = "agent_id")
    private Long agentId;

    /**
     * 监控指标类型
     */
    @Enumerated(EnumType.STRING)
    private AlertMetric metric;

    /**
     * 比较操作符
     */
    @Enumerated(EnumType.STRING)
    private AlertOperator operator;

    /**
     * 阈值
     */
    private Double threshold;

    /**
     * 告警条件表达式
     */
    private String condition;

    /**
     * 规则是否启用
     */
    private Boolean enabled;

    /**
     * 创建时间，自动设置
     */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}