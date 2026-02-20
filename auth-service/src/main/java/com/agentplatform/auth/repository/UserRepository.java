package com.agentplatform.auth.repository;

import com.agentplatform.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口
 *
 * <p>提供用户实体的数据访问操作，继承JPA Repository以获得
 * 基本的CRUD功能，并定义了用户认证相关的查询方法。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 包含用户的Optional对象，如果用户不存在则返回空Optional
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱地址
     * @return 包含用户的Optional对象，如果用户不存在则返回空Optional
     */
    Optional<User> findByEmail(String email);

    /**
     * 检查用户名是否已存在
     *
     * @param username 要检查的用户名
     * @return 如果用户名已存在返回true，否则返回false
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     *
     * @param email 要检查的邮箱地址
     * @return 如果邮箱已存在返回true，否则返回false
     */
    boolean existsByEmail(String email);
}