package com.agentplatform.logging.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 跨度信息实体类
 *
 * <p>表示分布式追踪中的一个跨度（Span），代表某个操作的执行过程。
 * 包含跨度的层级关系、执行时间、标签和关联的日志信息。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Data
public class SpanInfo {
    /**
     * 跨度ID，唯一标识符
     */
    private String spanId;

    /**
     * 父跨度ID，用于构建跨度树
     */
    private String parentSpanId;

    /**
     * 操作名称
     */
    private String operation;

    /**
     * 跨度开始时间
     */
    private LocalDateTime startTime;

    /**
     * 跨度结束时间
     */
    private LocalDateTime endTime;

    /**
     * 跨度执行耗时（毫秒）
     */
    private Long duration;

    /**
     * 跨度标签，用于存储键值对信息
     */
    private Map<String, Object> tags;

    /**
     * 关联的日志条目列表
     */
    private List<LogEntry> logs;
}