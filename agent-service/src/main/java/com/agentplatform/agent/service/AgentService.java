package com.agentplatform.agent.service;

import com.agentplatform.agent.entity.*;
import com.agentplatform.agent.repository.AgentRepository;
import com.agentplatform.agent.repository.AgentVersionRepository;
import com.agentplatform.agent.repository.GrayReleaseRepository;
import com.agentplatform.common.exception.BusinessException;
import com.agentplatform.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 智能体服务类
 *
 * <p>提供智能体的核心业务逻辑处理，包括智能体的增删改查、
 * 状态管理、版本控制等功能的实现。所有操作都包含权限验证
 * 和业务规则检查。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Service
@Transactional
public class AgentService {

    /**
     * 智能体数据访问对象
     */
    @Autowired
    private AgentRepository agentRepository;

    /**
     * 智能体版本数据访问对象
     */
    @Autowired
    private AgentVersionRepository agentVersionRepository;

    /**
     * 灰度发布数据访问对象
     */
    @Autowired
    private GrayReleaseRepository grayReleaseRepository;

    /**
     * 分页查询用户的智能体列表
     *
     * @param ownerId 所有者ID
     * @param pageable 分页参数
     * @return 智能体分页数据
     */
    public Page<Agent> getAgents(Long ownerId, Pageable pageable) {
        return agentRepository.findByOwnerId(ownerId, pageable);
    }

    /**
     * 根据ID查询智能体
     *
     * <p>查询指定ID的智能体，并进行权限验证确保用户只能访问自己的智能体。</p>
     *
     * @param id 智能体ID
     * @param ownerId 所有者ID
     * @return 包含智能体的Optional对象，如果不存在或无权限则返回空Optional
     */
    public Optional<Agent> getAgentById(Long id, Long ownerId) {
        return agentRepository.findByIdAndOwnerId(id, ownerId);
    }

    /**
     * 创建新智能体
     *
     * <p>创建新的智能体，首先检查名称唯一性，然后设置初始状态为草稿，
     * 最后保存到数据库。新创建的默认为草稿状态。</p>
     *
     * @param agent 要创建的智能体对象
     * @return 创建成功的智能体对象
     * @throws BusinessException 当智能体名称已存在时抛出
     */
    public Agent createAgent(Agent agent) {
        if (agentRepository.existsByName(agent.getName())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "Agent name already exists");
        }
        agent.setStatus(AgentStatus.DRAFT);
        return agentRepository.save(agent);
    }

    /**
     * 更新智能体信息
     *
     * <p>更新指定智能体的基本信息，包括名称、描述、端点URL等。
     * 进行权限验证确保用户只能更新自己的智能体。</p>
     *
     * @param id 智能体ID
     * @param ownerId 所有者ID
     * @param updatedAgent 包含更新信息的智能体对象
     * @return 更新后的智能体对象
     * @throws BusinessException 当智能体不存在或无权限时抛出
     */
    public Agent updateAgent(Long id, Long ownerId, Agent updatedAgent) {
        Agent existingAgent = agentRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found"));

        existingAgent.setName(updatedAgent.getName());
        existingAgent.setDescription(updatedAgent.getDescription());
        existingAgent.setEndpointUrl(updatedAgent.getEndpointUrl());
        existingAgent.setHealthCheckUrl(updatedAgent.getHealthCheckUrl());
        existingAgent.setFramework(updatedAgent.getFramework());
        existingAgent.setMetadata(updatedAgent.getMetadata());

        return agentRepository.save(existingAgent);
    }

    /**
     * 删除智能体
     *
     * <p>删除指定ID的智能体，进行权限验证确保用户只能删除自己的智能体。
     * 删除操作会级联删除相关的版本和灰度发布记录。</p>
     *
     * @param id 智能体ID
     * @param ownerId 所有者ID
     * @throws BusinessException 当智能体不存在或无权限时抛出
     */
    public void deleteAgent(Long id, Long ownerId) {
        Agent agent = agentRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found"));

        agentRepository.delete(agent);
    }

    /**
     * 更新智能体状态
     *
     * <p>更新指定智能体的运行状态，支持在不同状态间切换。
     * 状态变更会触发相应的业务逻辑处理。</p>
     *
     * @param id 智能体ID
     * @param ownerId 所有者ID
     * @param status 目标状态
     * @return 更新后的智能体对象
     * @throws BusinessException 当智能体不存在或无权限时抛出
     */
    public Agent updateAgentStatus(Long id, Long ownerId, AgentStatus status) {
        Agent agent = agentRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found"));

        agent.setStatus(status);
        return agentRepository.save(agent);
    }

    /**
     * 获取智能体版本列表
     *
     * <p>获取指定智能体的所有版本信息，按创建时间降序排列。
     * 首先验证用户对智能体的访问权限。</p>
     *
     * @param agentId 智能体ID
     * @param ownerId 所有者ID
     * @return 版本列表，按创建时间降序排列
     * @throws BusinessException 当智能体不存在或无权限时抛出
     */
    public List<AgentVersion> getAgentVersions(Long agentId, Long ownerId) {
        if (agentRepository.findByIdAndOwnerId(agentId, ownerId).isPresent()) {
            throw new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found");
        }
        return agentVersionRepository.findByAgentIdOrderByCreatedAtDesc(agentId);
    }

    /**
     * 创建智能体版本
     *
     * <p>为指定智能体创建新版本。首先验证智能体权限和版本号唯一性，
     * 然后创建版本并设置为非活跃状态。</p>
     *
     * @param agentId 智能体ID
     * @param ownerId 所有者ID
     * @param version 要创建的版本对象
     * @return 创建成功的版本对象
     * @throws BusinessException 当智能体不存在、无权限或版本号重复时抛出
     */
    public AgentVersion createAgentVersion(Long agentId, Long ownerId, AgentVersion version) {
        if (agentRepository.findByIdAndOwnerId(agentId, ownerId).isPresent()) {
            throw new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found");
        }

        if (agentVersionRepository.existsByAgentIdAndVersion(agentId, version.getVersion())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "Version already exists");
        }

        version.setAgentId(agentId);
        version.setIsActive(false);
        return agentVersionRepository.save(version);
    }

    /**
     * 激活智能体版本
     *
     * <p>将指定版本设置为活跃状态，同时将当前活跃版本设置为非活跃。
     * 活跃版本将被用于实际的服务请求处理。</p>
     *
     * @param agentId 智能体ID
     * @param ownerId 所有者ID
     * @param version 要激活的版本号
     * @return 激活成功的版本对象
     * @throws BusinessException 当智能体不存在、无权限或版本不存在时抛出
     */
    public AgentVersion activateAgentVersion(Long agentId, Long ownerId, String version) {
        if (agentRepository.findByIdAndOwnerId(agentId, ownerId).isPresent()) {
            throw new BusinessException(ErrorCode.AGENT_NOT_FOUND, "Agent not found");
        }

        AgentVersion versionToActivate = agentVersionRepository.findByAgentIdAndVersion(agentId, version)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Version not found"));

        // Deactivate current active version
        AgentVersion currentActive = agentVersionRepository.findByAgentIdAndIsActiveTrue(agentId).orElse(null);
        if (currentActive != null) {
            currentActive.setIsActive(false);
            agentVersionRepository.save(currentActive);
        }

        versionToActivate.setIsActive(true);
        return agentVersionRepository.save(versionToActivate);
    }
}