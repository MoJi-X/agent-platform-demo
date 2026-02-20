package com.agentplatform.auth.entity;

/**
 * 用户角色枚举
 *
 * <p>定义系统中可用的用户角色类型，按权限级别从高到低排列。
 * 每个角色对应不同的系统访问权限和功能操作权限。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
public enum UserRole {
    /**
     * 管理员角色
     * 拥有系统的完全访问权限，包括用户管理、系统配置等
     */
    ADMIN,

    /**
     * 操作员角色
     * 拥有业务操作的权限，可以进行数据管理和业务流程操作
     */
    OPERATOR,

    /**
     * 查看者角色
     * 只读权限，可以查看系统数据但不能进行修改操作
     */
    VIEWER
}