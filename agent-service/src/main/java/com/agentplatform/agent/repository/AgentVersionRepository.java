package com.agentplatform.agent.repository;

import com.agentplatform.agent.entity.AgentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 智能体版本数据访问接口
 *
 * <p>提供智能体版本实体的数据访问操作，包括版本查询、
 * 活跃版本管理和版本存在性检查等功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface AgentVersionRepository extends JpaRepository<AgentVersion, Long> {
    /**
     * 根据智能体ID查找版本列表，按创建时间降序排列
     *
     * @param agentId 智能体ID
     * @return 版本列表，按创建时间降序排列
     */
    List<AgentVersion> findByAgentIdOrderByCreatedAtDesc(Long agentId);

    /**
     * 根据智能体ID和版本号查找特定版本
     *
     * @param agentId 智能体ID
     * @param version 版本号
     * @return 包含版本的Optional对象，如果不存在则返回空Optional
     */
    Optional<AgentVersion> findByAgentIdAndVersion(Long agentId, String version);

    /**
     * 查找智能体的当前活跃版本
     *
     * @param agentId 智能体ID
     * @return 包含活跃版本的Optional对象，如果不存在则返回空Optional
     */
    Optional<AgentVersion> findByAgentIdAndIsActiveTrue(Long agentId);

    /**
     * 检查指定智能体的版本号是否已存在
     *
     * @param agentId 智能体ID
     * @param version 版本号
     * @return 如果版本已存在返回true，否则返回false
     */
    boolean existsByAgentIdAndVersion(Long agentId, String version);
}