package com.agentplatform.agent.controller;

import com.agentplatform.agent.entity.Agent;
import com.agentplatform.agent.entity.AgentStatus;
import com.agentplatform.agent.entity.AgentVersion;
import com.agentplatform.agent.service.AgentService;
import com.agentplatform.common.model.ApiResponse;
import com.agentplatform.common.model.PageResponse;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 智能体管理控制器
 *
 * <p>提供智能体的完整生命周期管理API，包括创建、查询、更新、删除、
 * 状态管理、版本控制等功能。所有接口都需要用户身份验证。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@RestController
@RequestMapping("/agents")
public class AgentController {

    /**
     * 智能体服务依赖注入
     */
    @Autowired
    private AgentService agentService;

    /**
     * 分页查询智能体列表
     *
     * <p>根据用户ID获取其拥有的智能体列表，支持分页和排序功能。
     * 默认按创建时间降序排列。</p>
     *
     * @param page 页码，从0开始，默认值0
     * @param size 每页大小，默认值10
     * @param sortBy 排序字段，默认值createdAt
     * @param sortDir 排序方向，asc或desc，默认值desc
     * @param userId 用户ID，从请求头中获取
     * @return 包含智能体分页数据的响应实体
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Agent>>> getAgents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestHeader("X-User-Id") Long userId
    ) {
        Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Agent> agentPage = agentService.getAgents(userId, pageable);
        PageResponse<Agent> response = new PageResponse<>(
                agentPage.getContent(),
                agentPage.getTotalElements(),
                page,
                size
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 根据ID获取智能体详情
     *
     * <p>获取指定ID的智能体详细信息，用户只能访问自己拥有的智能体。</p>
     *
     * @param id 智能体ID
     * @param userId 用户ID，从请求头中获取
     * @return 包含智能体详情的响应实体，如果不存在则返回404
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Agent>> getAgent(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return agentService.getAgentById(id, userId)
                .map(agent -> ResponseEntity.ok(ApiResponse.success(agent)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 创建新智能体
     *
     * <p>创建新的智能体，用户ID会自动设置到智能体的ownerId字段。
     * 新创建的默认为草稿状态。</p>
     *
     * @param agent 智能体信息
     * @param userId 用户ID，从请求头中获取
     * @return 包含创建的智能体的响应实体
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Agent>> createAgent(
            @RequestBody Agent agent,
            @RequestHeader("X-User-Id") Long userId
    ) {
        agent.setOwnerId(userId);
        Agent createdAgent = agentService.createAgent(agent);
        return ResponseEntity.ok(ApiResponse.success(createdAgent, "Agent created successfully"));
    }

    /**
     * 更新智能体信息
     *
     * <p>更新指定ID的智能体信息，用户只能更新自己拥有的智能体。
     * 更新时会自动设置最后修改时间。</p>
     *
     * @param id 智能体ID
     * @param agent 更新的智能体信息
     * @param userId 用户ID，从请求头中获取
     * @return 包含更新后的智能体的响应实体
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Agent>> updateAgent(
            @PathVariable Long id,
            @RequestBody Agent agent,
            @RequestHeader("X-User-Id") Long userId
    ) {
        Agent updatedAgent = agentService.updateAgent(id, userId, agent);
        return ResponseEntity.ok(ApiResponse.success(updatedAgent, "Agent updated successfully"));
    }

    /**
     * 删除智能体
     *
     * <p>删除指定ID的智能体，用户只能删除自己拥有的智能体。
     * 删除操作会同时删除相关的版本和灰度发布记录。</p>
     *
     * @param id 智能体ID
     * @param userId 用户ID，从请求头中获取
     * @return 删除成功的响应实体
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAgent(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId
    ) {
        agentService.deleteAgent(id, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Agent deleted successfully"));
    }

    /**
     * 更新智能体状态
     *
     * <p>更新指定智能体的运行状态，支持在草稿、活跃、非活跃、
     * 已废弃等状态之间切换。状态转换需要遵循业务规则。</p>
     *
     * @param id 智能体ID
     * @param request 状态更新请求，包含目标状态
     * @param userId 用户ID，从请求头中获取
     * @return 包含更新后的智能体的响应实体
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Agent>> updateAgentStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request,
            @RequestHeader("X-User-Id") Long userId
    ) {
        Agent agent = agentService.updateAgentStatus(id, userId, AgentStatus.valueOf(request.getStatus()));
        return ResponseEntity.ok(ApiResponse.success(agent, "Agent status updated successfully"));
    }

    /**
     * 获取智能体版本列表
     *
     * <p>获取指定智能体的所有版本信息，按创建时间降序排列。
     * 用户只能访问自己拥有的智能体的版本。</p>
     *
     * @param id 智能体ID
     * @param userId 用户ID，从请求头中获取
     * @return 包含版本列表的响应实体
     */
    @GetMapping("/{id}/versions")
    public ResponseEntity<ApiResponse<List<AgentVersion>>> getAgentVersions(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId
    ) {
        List<AgentVersion> versions = agentService.getAgentVersions(id, userId);
        return ResponseEntity.ok(ApiResponse.success(versions));
    }

    /**
     * 创建智能体版本
     *
     * <p>为指定智能体创建新版本，包含版本配置和提示词模板。
     * 新创建的版本默认为非活跃状态。</p>
     *
     * @param id 智能体ID
     * @param version 版本信息，包含版本号、配置等
     * @param userId 用户ID，从请求头中获取
     * @return 包含创建的版本信息的响应实体
     */
    @PostMapping("/{id}/versions")
    public ResponseEntity<ApiResponse<AgentVersion>> createAgentVersion(
            @PathVariable Long id,
            @RequestBody AgentVersion version,
            @RequestHeader("X-User-Id") Long userId
    ) {
        AgentVersion createdVersion = agentService.createAgentVersion(id, userId, version);
        return ResponseEntity.ok(ApiResponse.success(createdVersion, "Agent version created successfully"));
    }

    /**
     * 激活智能体版本
     *
     * <p>将指定版本设置为活跃状态，同时将同智能体的其他版本
     * 设置为非活跃状态。活跃版本将被用于实际服务。</p>
     *
     * @param id 智能体ID
     * @param version 版本号
     * @param userId 用户ID，从请求头中获取
     * @return 包含激活的版本信息的响应实体
     */
    @PutMapping("/{id}/versions/{version}/activate")
    public ResponseEntity<ApiResponse<AgentVersion>> activateAgentVersion(
            @PathVariable Long id,
            @PathVariable String version,
            @RequestHeader("X-User-Id") Long userId
    ) {
        AgentVersion activatedVersion = agentService.activateAgentVersion(id, userId, version);
        return ResponseEntity.ok(ApiResponse.success(activatedVersion, "Agent version activated successfully"));
    }

    /**
     * 状态更新请求数据类
     *
     * <p>封装智能体状态更新请求的数据结构。</p>
     */
    @Data
    public static class StatusUpdateRequest {
        /** 目标状态 */
        private String status;
    }
}