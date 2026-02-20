package com.agentplatform.monitor.entity;

/**
 * 告警操作符枚举
 *
 * <p>定义告警规则中支持的条件比较操作符，
 * 用于构建灵活的告警条件判断逻辑。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum AlertOperator {
    /**
     * 大于操作符
     */
    GREATER_THAN,

    /**
     * 小于操作符
     */
    LESS_THAN,

    /**
     * 等于操作符
     */
    EQUALS,

    /**
     * 不等于操作符
     */
    NOT_EQUALS,

    /**
     * 大于等于操作符
     */
    GREATER_THAN_OR_EQUALS,

    /**
     * 小于等于操作符
     */
    LESS_THAN_OR_EQUALS
}