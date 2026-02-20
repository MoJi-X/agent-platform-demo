package com.agentplatform.agent.repository;

import com.agentplatform.agent.entity.Agent;
import com.agentplatform.agent.entity.AgentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 智能体数据访问接口
 *
 * <p>提供智能体实体的数据访问操作，包括基本的CRUD功能和
 * 针对智能体管理的特定查询方法，支持分页、搜索和状态过滤。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {
    /**
     * 根据ID和所有者ID查找智能体
     *
     * @param id 智能体ID
     * @param ownerId 所有者ID
     * @return 包含智能体的Optional对象，如果不存在则返回空Optional
     */
    Optional<Agent> findByIdAndOwnerId(Long id, Long ownerId);

    /**
     * 根据所有者ID分页查找智能体
     *
     * @param ownerId 所有者ID
     * @param pageable 分页参数
     * @return 智能体分页结果
     */
    Page<Agent> findByOwnerId(Long ownerId, Pageable pageable);

    /**
     * 根据状态查找智能体列表
     *
     * @param status 智能体状态
     * @return 匹配状态的智能体列表
     */
    List<Agent> findByStatus(AgentStatus status);

    /**
     * 根据关键词搜索智能体
     *
     * <p>在智能体名称和描述中进行模糊搜索，支持分页。</p>
     *
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 匹配关键词的智能体分页结果
     */
    @Query("SELECT a FROM Agent a WHERE a.name LIKE %:keyword% OR a.description LIKE %:keyword%")
    Page<Agent> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 检查智能体名称是否已存在
     *
     * @param name 智能体名称
     * @return 如果名称已存在返回true，否则返回false
     */
    boolean existsByName(String name);
}