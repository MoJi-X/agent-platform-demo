package com.agentplatform.agent.service;

import com.agentplatform.agent.entity.Agent;
import com.agentplatform.agent.entity.AgentFramework;
import com.agentplatform.agent.entity.AgentStatus;
import com.agentplatform.agent.repository.AgentRepository;
import com.agentplatform.common.exception.BusinessException;
import com.agentplatform.common.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 智能体服务测试类
 *
 * <p>测试AgentService的各种功能，包括智能体的创建、查询、更新、删除、
 * 状态管理等核心业务逻辑。使用Mockito框架模拟依赖对象，确保测试的独立性。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
class AgentServiceTest {

    /**
     * 模拟智能体数据访问对象
     */
    @Mock
    private AgentRepository agentRepository;

    /**
     * 注入模拟对象的智能体服务对象
     */
    @InjectMocks
    private AgentService agentService;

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
     * 测试成功创建智能体
     *
     * <p>验证在提供有效参数的情况下，智能体创建功能正常工作，
     * 包括状态设置、数据保存和返回结果的正确性。</p>
     */
    @Test
    void shouldCreateAgentSuccessfully() {
        // Given
        Agent agent = new Agent();
        agent.setName("TestAgent");
        agent.setDescription("Test Description");
        agent.setFramework(AgentFramework.LANGCHAIN);
        agent.setOwnerId(1L);

        when(agentRepository.existsByName("TestAgent")).thenReturn(false);
        when(agentRepository.save(any(Agent.class))).thenAnswer(invocation -> {
            Agent savedAgent = invocation.getArgument(0);
            savedAgent.setId(1L);
            return savedAgent;
        });

        // When
        Agent result = agentService.createAgent(agent);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TestAgent", result.getName());
        assertEquals(AgentStatus.DRAFT, result.getStatus());
        assertEquals(AgentFramework.LANGCHAIN, result.getFramework());

        verify(agentRepository).save(agent);
    }

    /**
     * 测试智能体名称已存在时抛出异常
     *
     * <p>验证当尝试创建名称已存在的智能体时，系统正确抛出业务异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenAgentNameExists() {
        // Given
        Agent agent = new Agent();
        agent.setName("ExistingAgent");

        when(agentRepository.existsByName("ExistingAgent")).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            agentService.createAgent(agent);
        });

        assertEquals(ErrorCode.DUPLICATE_RESOURCE, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Agent name already exists"));
    }

    /**
     * 测试根据所有者成功获取智能体列表
     *
     * <p>验证分页查询功能正常工作，返回正确的智能体列表数据。</p>
     */
    @Test
    void shouldGetAgentsByOwnerSuccessfully() {
        // Given
        Long ownerId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        Agent agent = new Agent();
        agent.setId(1L);
        agent.setName("TestAgent");
        agent.setOwnerId(ownerId);

        Page<Agent> agentPage = new PageImpl<>(Collections.singletonList(agent));
        when(agentRepository.findByOwnerId(ownerId, pageable)).thenReturn(agentPage);

        // When
        Page<Agent> result = agentService.getAgents(ownerId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(agent.getId(), result.getContent().get(0).getId());
        assertEquals(agent.getName(), result.getContent().get(0).getName());
    }

    /**
     * 测试根据ID和所有者成功获取智能体
     *
     * <p>验证根据ID查询智能体功能正常工作，包括权限验证。</p>
     */
    @Test
    void shouldGetAgentByIdAndOwnerSuccessfully() {
        // Given
        Long agentId = 1L;
        Long ownerId = 1L;

        Agent agent = new Agent();
        agent.setId(agentId);
        agent.setName("TestAgent");
        agent.setOwnerId(ownerId);

        when(agentRepository.findByIdAndOwnerId(agentId, ownerId)).thenReturn(Optional.of(agent));

        // When
        Optional<Agent> result = agentService.getAgentById(agentId, ownerId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(agentId, result.get().getId());
        assertEquals("TestAgent", result.get().getName());
    }

    /**
     * 测试智能体不存在时抛出异常
     *
     * <p>验证当查询不存在的智能体时，系统正确抛出业务异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenAgentNotFound() {
        // Given
        Long agentId = 999L;
        Long ownerId = 1L;

        when(agentRepository.findByIdAndOwnerId(agentId, ownerId)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            agentService.getAgentById(agentId, ownerId);
        });

        assertEquals(ErrorCode.AGENT_NOT_FOUND, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Agent not found"));
    }

    /**
     * 测试成功更新智能体
     *
     * <p>验证智能体更新功能正常工作，包括字段更新和数据保存。</p>
     */
    @Test
    void shouldUpdateAgentSuccessfully() {
        // Given
        Long agentId = 1L;
        Long ownerId = 1L;

        Agent existingAgent = new Agent();
        existingAgent.setId(agentId);
        existingAgent.setName("OldName");
        existingAgent.setDescription("Old Description");
        existingAgent.setOwnerId(ownerId);

        Agent updatedAgent = new Agent();
        updatedAgent.setName("NewName");
        updatedAgent.setDescription("New Description");
        updatedAgent.setFramework(AgentFramework.DIFY);

        when(agentRepository.findByIdAndOwnerId(agentId, ownerId)).thenReturn(Optional.of(existingAgent));
        when(agentRepository.save(any(Agent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Agent result = agentService.updateAgent(agentId, ownerId, updatedAgent);

        // Then
        assertNotNull(result);
        assertEquals("NewName", result.getName());
        assertEquals("New Description", result.getDescription());
        assertEquals(AgentFramework.DIFY, result.getFramework());

        verify(agentRepository).save(existingAgent);
    }

    /**
     * 测试成功更新智能体状态
     *
     * <p>验证智能体状态更新功能正常工作，状态可以正确切换。</p>
     */
    @Test
    void shouldUpdateAgentStatusSuccessfully() {
        // Given
        Long agentId = 1L;
        Long ownerId = 1L;
        AgentStatus newStatus = AgentStatus.ACTIVE;

        Agent existingAgent = new Agent();
        existingAgent.setId(agentId);
        existingAgent.setStatus(AgentStatus.DRAFT);
        existingAgent.setOwnerId(ownerId);

        when(agentRepository.findByIdAndOwnerId(agentId, ownerId)).thenReturn(Optional.of(existingAgent));
        when(agentRepository.save(any(Agent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Agent result = agentService.updateAgentStatus(agentId, ownerId, newStatus);

        // Then
        assertNotNull(result);
        assertEquals(AgentStatus.ACTIVE, result.getStatus());

        verify(agentRepository).save(existingAgent);
    }

    /**
     * 测试成功删除智能体
     *
     * <p>验证智能体删除功能正常工作，包括权限验证和删除操作。</p>
     */
    @Test
    void shouldDeleteAgentSuccessfully() {
        // Given
        Long agentId = 1L;
        Long ownerId = 1L;

        Agent agent = new Agent();
        agent.setId(agentId);
        agent.setOwnerId(ownerId);

        when(agentRepository.findByIdAndOwnerId(agentId, ownerId)).thenReturn(Optional.of(agent));
        doNothing().when(agentRepository).delete(agent);

        // When
        agentService.deleteAgent(agentId, ownerId);

        // Then
        verify(agentRepository).delete(agent);
    }
}