package com.agentplatform.monitor.repository;

import com.agentplatform.monitor.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 告警规则数据访问接口
 *
 * <p>提供告警规则实体的数据访问操作，包括基本的CRUD功能和
 * 针对告警管理的特定查询方法。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    /**
     * 根据智能体ID查询告警规则
     *
     * @param agentId 智能体ID
     * @return 该智能体的告警规则列表
     */
    List<AlertRule> findByAgentId(Long agentId);

    /**
     * 查询所有启用的告警规则
     *
     * @return 启用的告警规则列表
     */
    List<AlertRule> findByEnabledTrue();

    /**
     * 检查规则名称是否已存在
     *
     * @param name 规则名称
     * @return 如果名称已存在返回true，否则返回false
     */
    boolean existsByName(String name);
}