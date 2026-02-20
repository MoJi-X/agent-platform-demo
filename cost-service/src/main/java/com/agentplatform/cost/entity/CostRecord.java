package com.agentplatform.cost.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成本记录实体类
 *
 * <p>表示智能体使用过程中的成本消耗记录，包含详细的用量统计、
 * 费用计算和相关联的追踪信息。用于成本分析和计费管理。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Entity
@Table(name = "cost_records")
@Data
public class CostRecord {
    /**
     * 成本记录ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 追踪ID，用于关联请求链路
     */
    @Column(name = "trace_id")
    private String traceId;

    /**
     * 关联的智能体ID
     */
    @Column(name = "agent_id")
    private Long agentId;

    /**
     * 用户ID
     */
    @Column(name = "user_id")
    private String userId;

    /**
     * 使用的模型类型
     */
    @Column(name = "model_type")
    private String modelType;

    /**
     * 输入token数量
     */
    @Column(name = "input_tokens")
    private Integer inputTokens;

    /**
     * 输出token数量
     */
    @Column(name = "output_tokens")
    private Integer outputTokens;

    /**
     * 单价（每token的价格）
     */
    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    /**
     * 总成本
     */
    @Column(name = "total_cost")
    private BigDecimal totalCost;

    /**
     * 记录创建时间，自动设置
     */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}