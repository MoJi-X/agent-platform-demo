package com.agentplatform.logging.service;

import com.agentplatform.logging.entity.AgentLog;
import com.agentplatform.logging.entity.TraceInfo;
import com.agentplatform.logging.repository.AgentLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 日志服务类
 *
 * <p>提供智能体调用日志的收集、存储、查询和分析功能。
 * 支持日志搜索、追踪信息获取、日志导出等核心业务逻辑。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Service
public class LoggingService {

    /**
     * 智能体日志数据访问对象
     */
    @Autowired
    private AgentLogRepository agentLogRepository;

    /**
     * JSON对象映射器
     */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 收集并保存日志记录
     *
     * <p>处理传入的日志记录，自动生成追踪ID（如果不存在），
     * 计算执行耗时，然后保存到Elasticsearch中。</p>
     *
     * @param log 要收集的日志记录
     * @return 保存后的日志记录，包含生成的ID
     */
    public AgentLog collectLog(AgentLog log) {
        if (log.getTraceId() == null) {
            log.setTraceId(UUID.randomUUID().toString());
        }

        if (log.getResponseTime() != null && log.getRequestTime() != null) {
            log.setDuration(
                    java.time.Duration.between(log.getRequestTime(), log.getResponseTime()).toMillis()
            );
        }

        return agentLogRepository.save(log);
    }

    /**
     * 搜索日志记录
     *
     * <p>根据智能体ID、用户ID和时间范围搜索日志记录，
     * 支持分页查询。至少需要提供一个搜索条件。</p>
     *
     * @param agentId 智能体ID（可选）
     * @param userId 用户ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码，从0开始
     * @param size 每页大小
     * @return 匹配的日志记录分页结果
     */
    public Page<AgentLog> searchLogs(String agentId, String userId, LocalDateTime startTime,
                                   LocalDateTime endTime, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        if (agentId != null && userId != null) {
            return agentLogRepository.findByAgentIdAndTimeRange(agentId, startTime, endTime, pageable);
        } else if (agentId != null) {
            return agentLogRepository.findByAgentIdAndTimeRange(agentId, startTime, endTime, pageable);
        } else if (userId != null) {
            return agentLogRepository.findByUserIdAndTimeRange(userId, startTime, endTime, pageable);
        } else {
            return Page.empty();
        }
    }

    /**
     * 获取追踪信息
     *
     * <p>根据追踪ID获取完整的追踪信息，包括开始时间、结束时间、
     * 状态和相关的基本信息。</p>
     *
     * @param traceId 追踪ID
     * @return 追踪信息对象，如果不存在则返回null
     */
    public TraceInfo getTrace(String traceId) {
        List<AgentLog> logs = agentLogRepository.findByTraceId(traceId);

        if (logs.isEmpty()) {
            return null;
        }

        AgentLog firstLog = logs.get(0);
        TraceInfo traceInfo = new TraceInfo();
        traceInfo.setTraceId(traceId);
        traceInfo.setAgentId(firstLog.getAgentId());
        traceInfo.setUserId(firstLog.getUserId());
        traceInfo.setStatus(firstLog.getStatus());

        if (!logs.isEmpty()) {
            LocalDateTime earliestTime = logs.stream()
                    .map(AgentLog::getRequestTime)
                    .min(LocalDateTime::compareTo)
                    .orElse(null);

            LocalDateTime latestTime = logs.stream()
                    .map(AgentLog::getResponseTime)
                    .filter(time -> time != null)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            traceInfo.setStartTime(earliestTime);
            traceInfo.setEndTime(latestTime);
        }

        return traceInfo;
    }

    /**
     * 获取智能体的追踪记录
     *
     * <p>获取指定智能体在时间范围内的所有追踪记录，
     * 返回完整的日志列表用于进一步分析。</p>
     *
     * @param agentId 智能体ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 匹配的日志记录列表
     */
    public List<AgentLog> getAgentTraces(String agentId, LocalDateTime startTime, LocalDateTime endTime) {
        return agentLogRepository.findByAgentIdAndTimeRange(agentId, startTime, endTime, Pageable.unpaged()).getContent();
    }

    /**
     * 导出日志记录
     *
     * <p>根据指定的条件导出日志记录，通常用于生成报告或数据备份。
     * 实际实现会生成文件并提供下载链接。</p>
     *
     * @param agentId 智能体ID（可选）
     * @param userId 用户ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    public void exportLogs(String agentId, String userId, LocalDateTime startTime, LocalDateTime endTime) {
        // Implementation for log export functionality
        // This would typically generate a file and provide download link
    }
}