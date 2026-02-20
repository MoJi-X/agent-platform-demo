package com.agentplatform.logging.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 追踪信息实体类
 *
 * <p>表示一次完整的分布式追踪记录，包含整个请求链路的信息。
 * 由一个或多个相关的跨度（Span）组成，用于性能分析和问题排查。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Data
public class TraceInfo {
    /**
     * 追踪ID，唯一标识符
     */
    private String traceId;

    /**
     * 关联的智能体ID
     */
    private String agentId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 追踪开始时间
     */
    private LocalDateTime startTime;

    /**
     * 追踪结束时间
     */
    private LocalDateTime endTime;

    /**
     * 追踪状态（SUCCESS, ERROR等）
     */
    private String status;

    /**
     * 包含的跨度列表
     */
    private List<SpanInfo> spans;
}