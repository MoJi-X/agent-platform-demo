package com.agentplatform.auth.service;

import com.agentplatform.auth.entity.User;
import com.agentplatform.auth.entity.UserRole;
import com.agentplatform.auth.repository.UserRepository;
import com.agentplatform.common.exception.BusinessException;
import com.agentplatform.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 认证服务类
 *
 * <p>提供用户认证和授权相关的核心业务逻辑，包括用户登录验证、
 * 令牌管理、用户信息获取和用户账户创建等功能。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Service
public class AuthService {

    /**
     * 用户数据访问对象
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * 密码编码器
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * JWT令牌服务
     */
    @Autowired
    private JwtTokenService jwtTokenService;

    /**
     * 用户登录认证
     *
     * <p>验证用户凭据并生成访问令牌。首先根据用户名查找用户，
     * 然后验证密码的正确性，最后生成JWT访问令牌和刷新令牌。</p>
     *
     * @param username 用户名
     * @param password 密码
     * @return 包含访问令牌和刷新令牌的Map
     * @throws BusinessException 当用户名或密码无效时抛出
     */
    public Map<String, String> login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwtTokenService.generateToken(user.getUsername());
        String refreshToken = jwtTokenService.generateRefreshToken(user.getUsername());

        return Map.of(
                "access_token", token,
                "refresh_token", refreshToken,
                "token_type", "Bearer"
        );
    }

    /**
     * 刷新访问令牌
     *
     * <p>使用有效的刷新令牌生成新的访问令牌。首先验证刷新令牌的有效性，
     * 如果验证通过则生成新的访问令牌返回给客户端。</p>
     *
     * @param refreshToken 刷新令牌
     * @return 包含新访问令牌的Map
     * @throws BusinessException 当刷新令牌无效时抛出
     */
    public Map<String, String> refreshToken(String refreshToken) {
        String username = jwtTokenService.extractUsername(refreshToken);

        if (jwtTokenService.isTokenValid(refreshToken, username)) {
            String newAccessToken = jwtTokenService.generateToken(username);
            return Map.of(
                    "access_token", newAccessToken,
                    "token_type", "Bearer"
            );
        }

        throw new BusinessException(ErrorCode.INVALID_TOKEN, "Invalid refresh token");
    }

    /**
     * 获取当前用户信息
     *
     * <p>根据JWT令牌解析用户名，然后从数据库中获取对应的用户信息。
     * 用于验证令牌有效性的同时返回用户详细资料。</p>
     *
     * @param token JWT访问令牌
     * @return 用户实体对象
     * @throws BusinessException 当令牌无效或用户不存在时抛出
     */
    public User getCurrentUser(String token) {
        String username = jwtTokenService.extractUsername(token);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "User not found"));
    }

    /**
     * 创建新用户
     *
     * <p>创建新的用户账户。首先检查用户名和邮箱的唯一性，
     * 然后创建用户对象并加密存储密码，最后保存到数据库。</p>
     *
     * @param username 用户名
     * @param password 密码（明文，方法内部会进行加密）
     * @param email 邮箱地址
     * @param role 用户角色
     * @param department 所属部门
     * @return 创建成功的用户实体对象
     * @throws BusinessException 当用户名或邮箱已存在时抛出
     */
    public User createUser(String username, String password, String email, UserRole role, String department) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole(role);
        user.setDepartment(department);

        return userRepository.save(user);
    }
}