package com.agentplatform.agent.entity;

/**
 * 灰度发布策略枚举
 *
 * <p>定义灰度发布的不同策略类型，用于控制新版本的发布范围和方式。
 * 不同的策略适用于不同的业务场景和发布需求。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum GrayReleaseStrategy {
    /**
     * 百分比策略
     * 按用户流量百分比进行灰度发布，如10%、20%等
     */
    PERCENTAGE,

    /**
     * 用户组策略
     * 针对特定的用户组进行灰度发布，如VIP用户、测试用户等
     */
    USER_GROUP,

    /**
     * 地理策略
     * 按地域进行灰度发布，如特定城市、省份或国家
     */
    GEOGRAPHICAL
}