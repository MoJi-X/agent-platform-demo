package com.agentplatform.agent.repository;

import com.agentplatform.agent.entity.GrayRelease;
import com.agentplatform.agent.entity.GrayReleaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 灰度发布数据访问接口
 *
 * <p>提供灰度发布实体的数据访问操作，包括发布记录查询、
 * 状态管理和发布存在性检查等功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface GrayReleaseRepository extends JpaRepository<GrayRelease, Long> {
    /**
     * 根据智能体ID查找灰度发布记录
     *
     * @param agentId 智能体ID
     * @return 灰度发布记录列表
     */
    List<GrayRelease> findByAgentId(Long agentId);

    /**
     * 根据智能体ID和版本ID查找特定的灰度发布记录
     *
     * @param agentId 智能体ID
     * @param versionId 版本ID
     * @return 包含灰度发布记录的Optional对象，如果不存在则返回空Optional
     */
    Optional<GrayRelease> findByAgentIdAndVersionId(Long agentId, Long versionId);

    /**
     * 根据状态查找灰度发布记录
     *
     * @param status 灰度发布状态
     * @return 匹配状态的灰度发布记录列表
     */
    List<GrayRelease> findByStatus(GrayReleaseStatus status);

    /**
     * 检查指定智能体和版本的灰度发布记录是否存在
     *
     * @param agentId 智能体ID
     * @param versionId 版本ID
     * @return 如果记录存在返回true，否则返回false
     */
    boolean existsByAgentIdAndVersionId(Long agentId, Long versionId);
}