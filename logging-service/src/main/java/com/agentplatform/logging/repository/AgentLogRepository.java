package com.agentplatform.logging.repository;

import com.agentplatform.logging.entity.AgentLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 智能体日志数据访问接口
 *
 * <p>提供智能体日志实体的数据访问操作，基于Elasticsearch实现。
 * 支持按追踪ID、智能体ID、用户ID、时间范围等条件查询日志记录，
 * 提供高效的全文搜索和聚合分析能力。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface AgentLogRepository extends ElasticsearchRepository<AgentLog, String> {

    /**
     * 根据追踪ID查询日志记录
     *
     * @param traceId 追踪ID
     * @return 匹配的日志记录列表
     */
    List<AgentLog> findByTraceId(String traceId);

    /**
     * 根据智能体ID查询日志记录
     *
     * @param agentId 智能体ID
     * @return 匹配的日志记录列表
     */
    List<AgentLog> findByAgentId(String agentId);

    /**
     * 根据用户ID查询日志记录
     *
     * @param userId 用户ID
     * @return 匹配的日志记录列表
     */
    List<AgentLog> findByUserId(String userId);

    /**
     * 根据请求时间范围查询日志记录
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 匹配的日志记录列表
     */
    List<AgentLog> findByRequestTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据智能体ID和时间范围查询日志记录（分页）
     *
     * <p>使用Elasticsearch原生查询DSL实现复合条件查询，
     * 支持按智能体ID和时间范围过滤日志记录。</p>
     *
     * @param agentId 智能体ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 匹配的日志记录分页结果
     */
    @Query("{" +
            "  \"bool\": {" +
            "    \"must\": [" +
            "      { \"term\": { \"agentId\": \"?0\" } }," +
            "      { \"range\": { \"requestTime\": { \"gte\": \"?1\", \"lte\": \"?2\" } } }" +
            "    ]" +
            "  }" +
            "}")
    Page<AgentLog> findByAgentIdAndTimeRange(String agentId, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据用户ID和时间范围查询日志记录（分页）
     *
     * <p>使用Elasticsearch原生查询DSL实现复合条件查询，
     * 支持按用户ID和时间范围过滤日志记录。</p>
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 匹配的日志记录分页结果
     */
    @Query("{" +
            "  \"bool\": {" +
            "    \"must\": [" +
            "      { \"term\": { \"userId\": \"?0\" } }," +
            "      { \"range\": { \"requestTime\": { \"gte\": \"?1\", \"lte\": \"?2\" } } }" +
            "    ]" +
            "  }" +
            "}")
    Page<AgentLog> findByUserIdAndTimeRange(String userId, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
}