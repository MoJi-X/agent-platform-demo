package com.agentplatform.agent.entity;

/**
 * 智能体状态枚举
 *
 * <p>定义智能体在生命周期中的不同状态，反映智能体的当前运行状态
 * 和管理状态。状态转换遵循特定的业务规则。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum AgentStatus {
    /**
     * 草稿状态
     * 智能体正在创建或配置中，尚未发布
     */
    DRAFT,

    /**
     * 活跃状态
     * 智能体已发布并正常运行，可以提供服务
     */
    ACTIVE,

    /**
     * 非活跃状态
     * 智能体被临时停用，不对外提供服务
     */
    INACTIVE,

    /**
     * 已废弃状态
     * 智能体已被废弃，建议不再使用
     */
    DEPRECATED
}