package com.agentplatform.agent.entity;

/**
 * 灰度发布状态枚举
 *
 * <p>定义灰度发布过程的各个状态，反映发布任务的执行进度和结果。
 * 状态转换遵循特定的业务流程。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum GrayReleaseStatus {
    /**
     * 等待中
     * 灰度发布任务已创建，等待执行
     */
    PENDING,

    /**
     * 运行中
     * 灰度发布正在执行中
     */
    RUNNING,

    /**
     * 已完成
     * 灰度发布成功完成
     */
    COMPLETED,

    /**
     * 失败
     * 灰度发布执行失败
     */
    FAILED,

    /**
     * 已取消
     * 灰度发布被手动取消
     */
    CANCELLED
}