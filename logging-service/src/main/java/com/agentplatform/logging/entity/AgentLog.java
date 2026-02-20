package com.agentplatform.logging.entity;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.LocalDateTime;

/**
 * 智能体调用日志实体类
 *
 * <p>表示智能体的一次完整调用记录，包含请求响应信息、
 * 执行时间、性能指标、错误信息和成本数据。使用Elasticsearch
 * 作为存储后端，支持高效的日志查询和分析。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Document(indexName = "agent-logs")
@Data
public class AgentLog {
    /**
     * 日志记录ID，Elasticsearch自动生成
     */
    @Id
    private String id;

    /**
     * 分布式追踪ID
     */
    @Field(type = FieldType.Keyword)
    private String traceId;

    /**
     * 智能体ID
     */
    @Field(type = FieldType.Keyword)
    private String agentId;

    /**
     * 用户ID
     */
    @Field(type = FieldType.Keyword)
    private String userId;

    /**
     * 请求时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime requestTime;

    /**
     * 响应时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime responseTime;

    /**
     * 执行耗时（毫秒）
     */
    @Field(type = FieldType.Long)
    private Long duration;

    /**
     * 调用状态（SUCCESS, ERROR等）
     */
    @Field(type = FieldType.Keyword)
    private String status;

    /**
     * 错误信息
     */
    @Field(type = FieldType.Text)
    private String errorMessage;

    /**
     * 输入token数量
     */
    @Field(type = FieldType.Integer)
    private Integer inputTokens;

    /**
     * 输出token数量
     */
    @Field(type = FieldType.Integer)
    private Integer outputTokens;

    /**
     * 调用成本
     */
    @Field(type = FieldType.ScaledFloat, scalingFactor = 100.0)
    private Double cost;

    /**
     * 请求数据，JSON格式
     */
    @Field(type = FieldType.Object)
    private JsonNode requestData;

    /**
     * 响应数据，JSON格式
     */
    @Field(type = FieldType.Object)
    private JsonNode responseData;

    /**
     * 扩展元数据，JSON格式
     */
    @Field(type = FieldType.Object)
    private JsonNode metadata;
}