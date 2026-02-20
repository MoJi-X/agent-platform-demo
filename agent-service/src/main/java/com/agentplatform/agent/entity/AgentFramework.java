package com.agentplatform.agent.entity;

/**
 * 智能体框架枚举
 *
 * <p>定义系统中支持的智能体开发框架类型。
 * 不同的框架有不同的特性和集成方式。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum AgentFramework {
    /**
     * LangChain框架
     * 基于Python的开源框架，提供丰富的LLM应用开发工具
     */
    LANGCHAIN,

    /**
     * Dify框架
     * 开源的LLM应用开发平台，提供可视化的应用编排
     */
    DIFY,

    /**
     * 自定义框架
     * 用户自定义开发的智能体框架
     */
    CUSTOM
}