package com.agentplatform.logging.service;

import com.agentplatform.logging.entity.AgentLog;
import com.agentplatform.logging.repository.AgentLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 日志服务测试类
 *
 * <p>测试LoggingService的各种功能，包括日志收集、搜索、追踪获取等。
 * 使用Mockito框架模拟依赖对象，确保单元测试的独立性。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
class LoggingServiceTest {

    /**
     * 模拟智能体日志数据访问对象
     */
    @Mock
    private AgentLogRepository agentLogRepository;

    /**
     * 模拟JSON对象映射器
     */
    @Mock
    private ObjectMapper objectMapper;

    /**
     * 注入模拟对象的日志服务对象
     */
    @InjectMocks
    private LoggingService loggingService;

    /**
     * 测试前置设置
     *
     * <p>在每个测试方法执行前初始化模拟对象。</p>
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试成功收集日志
     *
     * <p>验证日志收集功能正常工作，包括自动生成追踪ID、
     * 计算耗时和数据保存。</p>
     */
    @Test
    void shouldCollectLogSuccessfully() {
        // Given
        AgentLog log = new AgentLog();
        log.setAgentId("agent-1");
        log.setUserId("user-1");
        log.setRequestTime(LocalDateTime.now());
        log.setResponseTime(LocalDateTime.now().plusSeconds(1));
        log.setStatus("SUCCESS");

        when(agentLogRepository.save(any(AgentLog.class))).thenAnswer(invocation -> {
            AgentLog savedLog = invocation.getArgument(0);
            savedLog.setId("log-123");
            return savedLog;
        });

        // When
        AgentLog result = loggingService.collectLog(log);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getTraceId()); // Should be auto-generated
        assertNotNull(result.getDuration()); // Should be calculated
        assertEquals("log-123", result.getId());

        verify(agentLogRepository).save(log);
    }

    /**
     * 测试未提供追踪ID时自动生成
     *
     * <p>验证当日志记录没有追踪ID时，系统能够自动生成UUID。</p>
     */
    @Test
    void shouldGenerateTraceIdWhenNotProvided() {
        // Given
        AgentLog log = new AgentLog();
        log.setAgentId("agent-1");
        log.setUserId("user-1");
        // traceId is null

        when(agentLogRepository.save(any(AgentLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AgentLog result = loggingService.collectLog(log);

        // Then
        assertNotNull(result.getTraceId());
        assertTrue(result.getTraceId().length() > 0);
    }

    /**
     * 测试计算执行耗时
     *
     * <p>验证当提供请求和响应时间时，系统正确计算执行耗时。</p>
     */
    @Test
    void shouldCalculateDurationWhenBothTimesProvided() {
        // Given
        LocalDateTime requestTime = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
        LocalDateTime responseTime = LocalDateTime.of(2024, 1, 1, 10, 0, 2);

        AgentLog log = new AgentLog();
        log.setRequestTime(requestTime);
        log.setResponseTime(responseTime);

        when(agentLogRepository.save(any(AgentLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AgentLog result = loggingService.collectLog(log);

        // Then
        assertNotNull(result.getDuration());
        assertEquals(2000L, result.getDuration()); // 2 seconds = 2000 milliseconds
    }

    @Test
    void shouldSearchLogsByAgentIdSuccessfully() {
        // Given
        String agentId = "agent-1";
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();
        int page = 0;
        int size = 10;

        AgentLog log = new AgentLog();
        log.setId("log-123");
        log.setAgentId(agentId);

        Page<AgentLog> logPage = new PageImpl<>(Collections.singletonList(log));
        when(agentLogRepository.findByAgentIdAndTimeRange(agentId, startTime, endTime, PageRequest.of(page, size)))
                .thenReturn(logPage);

        // When
        Page<AgentLog> result = loggingService.searchLogs(agentId, null, startTime, endTime, page, size);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(agentId, result.getContent().get(0).getAgentId());
    }

    @Test
    void shouldSearchLogsByUserIdSuccessfully() {
        // Given
        String userId = "user-1";
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();
        int page = 0;
        int size = 10;

        AgentLog log = new AgentLog();
        log.setId("log-456");
        log.setUserId(userId);

        Page<AgentLog> logPage = new PageImpl<>(Collections.singletonList(log));
        when(agentLogRepository.findByUserIdAndTimeRange(userId, startTime, endTime, PageRequest.of(page, size)))
                .thenReturn(logPage);

        // When
        Page<AgentLog> result = loggingService.searchLogs(null, userId, startTime, endTime, page, size);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(userId, result.getContent().get(0).getUserId());
    }

    @Test
    void shouldReturnEmptyPageWhenNoFiltersProvided() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();
        int page = 0;
        int size = 10;

        // When
        Page<AgentLog> result = loggingService.searchLogs(null, null, startTime, endTime, page, size);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    void shouldGetTraceSuccessfully() {
        // Given
        String traceId = "trace-123";

        AgentLog log1 = new AgentLog();
        log1.setTraceId(traceId);
        log1.setAgentId("agent-1");
        log1.setUserId("user-1");
        log1.setRequestTime(LocalDateTime.of(2024, 1, 1, 10, 0, 0));
        log1.setResponseTime(LocalDateTime.of(2024, 1, 1, 10, 0, 1));
        log1.setStatus("SUCCESS");

        AgentLog log2 = new AgentLog();
        log2.setTraceId(traceId);
        log2.setRequestTime(LocalDateTime.of(2024, 1, 1, 10, 0, 2));
        log2.setResponseTime(LocalDateTime.of(2024, 1, 1, 10, 0, 3));

        when(agentLogRepository.findByTraceId(traceId)).thenReturn(List.of(log1, log2));

        // When
        var result = loggingService.getTrace(traceId);

        // Then
        assertNotNull(result);
        assertEquals(traceId, result.getTraceId());
        assertEquals("agent-1", result.getAgentId());
        assertEquals("user-1", result.getUserId());
        assertEquals("SUCCESS", result.getStatus());
        assertNotNull(result.getStartTime());
        assertNotNull(result.getEndTime());
    }

    @Test
    void shouldReturnNullWhenTraceNotFound() {
        // Given
        String traceId = "non-existent-trace";
        when(agentLogRepository.findByTraceId(traceId)).thenReturn(Collections.emptyList());

        // When
        var result = loggingService.getTrace(traceId);

        // Then
        assertNull(result);
    }

    @Test
    void shouldGetAgentTracesSuccessfully() {
        // Given
        String agentId = "agent-1";
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();

        AgentLog log = new AgentLog();
        log.setId("log-123");
        log.setAgentId(agentId);

        when(agentLogRepository.findByAgentIdAndTimeRange(agentId, startTime, endTime, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(Collections.singletonList(log)));

        // When
        List<AgentLog> result = loggingService.getAgentTraces(agentId, startTime, endTime);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(agentId, result.get(0).getAgentId());
    }
}