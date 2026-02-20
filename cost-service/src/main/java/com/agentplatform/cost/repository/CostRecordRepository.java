package com.agentplatform.cost.repository;

import com.agentplatform.cost.entity.CostRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 成本记录数据访问接口
 *
 * <p>提供成本记录实体的数据访问操作，包括基本的CRUD功能和
 * 成本统计分析相关的查询方法，支持按智能体、用户、时间范围等维度查询。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface CostRecordRepository extends JpaRepository<CostRecord, Long> {
    /**
     * 根据智能体ID查询成本记录
     *
     * @param agentId 智能体ID
     * @return 该智能体的成本记录列表
     */
    List<CostRecord> findByAgentId(Long agentId);

    /**
     * 根据用户ID查询成本记录
     *
     * @param userId 用户ID
     * @return 该用户的成本记录列表
     */
    List<CostRecord> findByUserId(String userId);

    /**
     * 根据时间范围查询成本记录
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时间范围内的成本记录列表
     */
    List<CostRecord> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 计算指定智能体的总成本
     *
     * @param agentId 智能体ID
     * @return 该智能体的总成本，如果没有记录则返回null
     */
    @Query("SELECT SUM(c.totalCost) FROM CostRecord c WHERE c.agentId = :agentId")
    BigDecimal getTotalCostByAgentId(@Param("agentId") Long agentId);

    /**
     * 计算指定用户的总成本
     *
     * @param userId 用户ID
     * @return 该用户的总成本，如果没有记录则返回null
     */
    @Query("SELECT SUM(c.totalCost) FROM CostRecord c WHERE c.userId = :userId")
    BigDecimal getTotalCostByUserId(@Param("userId") String userId);

    /**
     * 计算指定时间范围内的总成本
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时间范围内的总成本，如果没有记录则返回null
     */
    @Query("SELECT SUM(c.totalCost) FROM CostRecord c WHERE c.createdAt BETWEEN :startTime AND :endTime")
    BigDecimal getTotalCostByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}