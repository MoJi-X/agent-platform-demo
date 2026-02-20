package com.agentplatform.logging.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 日志条目实体类
 *
 * <p>表示单条日志记录的基本结构，包含时间戳、日志级别、
 * 消息内容和扩展字段。用于结构化日志的存储和传输。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Data
public class LogEntry {
    /**
     * 日志时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 日志级别（INFO, WARN, ERROR等）
     */
    private String level;

    /**
     * 日志消息内容
     */
    private String message;

    /**
     * 扩展字段，用于存储额外的结构化数据
     */
    private Map<String, Object> fields;
}