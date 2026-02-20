package com.agentplatform.monitor.entity;

/**
 * 告警指标枚举
 *
 * <p>定义系统中可监控的指标类型，用于告警规则的配置。
 * 每个指标对应不同的监控维度和告警策略。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum AlertMetric {
    /**
     * 响应时间指标
     * 监控智能体响应时间的平均值、最大值等
     */
    RESPONSE_TIME,

    /**
     * 错误率指标
     * 监控请求失败的比例
     */
    ERROR_RATE,

    /**
     * 请求数量指标
     * 监控单位时间内的请求量
     */
    REQUEST_COUNT,

    /**
     * CPU使用率指标
     * 监控系统或服务的CPU使用情况
     */
    CPU_USAGE,

    /**
     * 内存使用率指标
     * 监控系统或服务的内存使用情况
     */
    MEMORY_USAGE,

    /**
     * 单请求成本指标
     * 监控每个请求的平均成本
     */
    COST_PER_REQUEST
}