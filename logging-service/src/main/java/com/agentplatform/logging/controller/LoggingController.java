package com.agentplatform.logging.controller;

import com.agentplatform.logging.entity.AgentLog;
import com.agentplatform.logging.entity.TraceInfo;
import com.agentplatform.logging.service.LoggingService;
import com.agentplatform.common.model.ApiResponse;
import com.agentplatform.common.model.PageResponse;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日志管理控制器
 *
 * <p>提供日志收集、查询、追踪和导出等REST API接口。
 * 支持按多种条件搜索日志，获取分布式追踪信息，
 * 以及日志数据的导出功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@RestController
@RequestMapping("/logs")
public class LoggingController {

    /**
     * 日志服务依赖注入
     */
    @Autowired
    private LoggingService loggingService;

    /**
     * 收集日志记录
     *
     * <p>接收并保存智能体调用日志，自动生成追踪ID和计算耗时。</p>
     *
     * @param log 日志记录数据
     * @return 包含保存的日志记录的响应实体
     */
    @PostMapping("/collect")
    public ResponseEntity<ApiResponse<AgentLog>> collectLog(@RequestBody AgentLog log) {
        AgentLog savedLog = loggingService.collectLog(log);
        return ResponseEntity.ok(ApiResponse.success(savedLog, "Log collected successfully"));
    }

    /**
     * 搜索日志记录
     *
     * <p>根据智能体ID、用户ID和时间范围搜索日志记录，支持分页。</p>
     *
     * @param agentId 智能体ID（可选）
     * @param userId 用户ID（可选）
     * @param startTime 开始时间字符串（可选）
     * @param endTime 结束时间字符串（可选）
     * @param page 页码，默认值0
     * @param size 每页大小，默认值10
     * @return 包含日志分页数据的响应实体
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<AgentLog>>> searchLogs(
            @RequestParam(required = false) String agentId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime) : LocalDateTime.now().minusDays(1);
        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime) : LocalDateTime.now();

        Page<AgentLog> logPage = loggingService.searchLogs(agentId, userId, start, end, page, size);
        PageResponse<AgentLog> response = new PageResponse<>(
                logPage.getContent(),
                logPage.getTotalElements(),
                page,
                size
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 获取追踪信息
     *
     * <p>根据追踪ID获取完整的分布式追踪信息。</p>
     *
     * @param traceId 追踪ID
     * @return 包含追踪信息的响应实体，如果不存在则返回404
     */
    @GetMapping("/trace/{traceId}")
    public ResponseEntity<ApiResponse<TraceInfo>> getTrace(@PathVariable String traceId) {
        TraceInfo traceInfo = loggingService.getTrace(traceId);
        if (traceInfo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ApiResponse.success(traceInfo));
    }

    /**
     * 获取智能体追踪记录
     *
     * <p>获取指定智能体在时间范围内的所有追踪记录。</p>
     *
     * @param agentId 智能体ID
     * @param startTime 开始时间字符串（可选）
     * @param endTime 结束时间字符串（可选）
     * @return 包含追踪记录列表的响应实体
     */
    @GetMapping("/agents/{agentId}/traces")
    public ResponseEntity<ApiResponse<List<AgentLog>>> getAgentTraces(
            @PathVariable String agentId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime
    ) {
        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime) : LocalDateTime.now().minusDays(1);
        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime) : LocalDateTime.now();

        List<AgentLog> traces = loggingService.getAgentTraces(agentId, start, end);
        return ResponseEntity.ok(ApiResponse.success(traces));
    }

    /**
     * 导出日志记录
     *
     * <p>根据指定条件导出日志记录，启动异步导出任务。</p>
     *
     * @param request 导出请求参数
     * @return 包含导出任务状态的响应实体
     */
    @PostMapping("/export")
    public ResponseEntity<ApiResponse<String>> exportLogs(@RequestBody ExportLogsRequest request) {
        loggingService.exportLogs(request.getAgentId(), request.getUserId(),
                request.getStartTime(), request.getEndTime());
        return ResponseEntity.ok(ApiResponse.success("Export initiated", "Logs export started"));
    }

    /**
     * 日志导出请求数据类
     *
     * <p>封装日志导出请求的参数信息。</p>
     */
    @Data
    public static class ExportLogsRequest {
        /** 智能体ID（可选） */
        private String agentId;
        /** 用户ID（可选） */
        private String userId;
        /** 开始时间 */
        private LocalDateTime startTime;
        /** 结束时间 */
        private LocalDateTime endTime;
    }
}