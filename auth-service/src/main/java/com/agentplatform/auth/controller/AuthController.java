package com.agentplatform.auth.controller;

import com.agentplatform.auth.entity.User;
import com.agentplatform.auth.entity.UserRole;
import com.agentplatform.auth.service.AuthService;
import com.agentplatform.common.model.ApiResponse;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 *
 * <p>提供用户认证相关的REST API接口，包括登录、注册、令牌刷新、
 * 用户信息获取和登出等功能。所有接口都遵循RESTful设计原则。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    /**
     * 认证服务依赖注入
     */
    @Autowired
    private AuthService authService;

    /**
     * 用户登录接口
     *
     * <p>验证用户凭据并生成访问令牌和刷新令牌。
     * 成功登录后返回包含access_token和refresh_token的响应。</p>
     *
     * @param request 登录请求对象，包含用户名和密码
     * @return 包含令牌信息的响应实体
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@RequestBody LoginRequest request) {
        Map<String, String> tokens = authService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.success(tokens, "Login successful"));
    }

    /**
     * 刷新访问令牌接口
     *
     * <p>使用有效的刷新令牌生成新的访问令牌和刷新令牌。
     * 用于在访问令牌过期时延长用户会话。</p>
     *
     * @param request 刷新令牌请求对象
     * @return 包含新令牌信息的响应实体
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Map<String, String>>> refresh(@RequestBody RefreshTokenRequest request) {
        Map<String, String> tokens = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(tokens, "Token refreshed"));
    }

    /**
     * 用户登出接口
     *
     * <p>处理用户登出请求。在实际生产环境中，应该将令牌加入黑名单
     * 以防止令牌在有效期内被继续使用。当前实现为简化版本。</p>
     *
     * @param authHeader Authorization请求头，包含Bearer令牌
     * @return 登出成功的响应实体
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        // In a real implementation, you would add the token to a blacklist
        return ResponseEntity.ok(ApiResponse.success(null, "Logout successful"));
    }

    /**
     * 获取当前用户信息接口
     *
     * <p>根据提供的JWT令牌解析并返回当前登录用户的基本信息。
     * 用于前端获取用户资料和权限信息。</p>
     *
     * @param authHeader Authorization请求头，格式为"Bearer {token}"
     * @return 包含当前用户信息的响应实体
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Remove "Bearer " prefix
        User user = authService.getCurrentUser(token);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * 用户注册接口
     *
     * <p>创建新用户账户。接收用户基本信息，验证数据有效性后
     * 在系统中创建新用户记录并返回用户信息。</p>
     *
     * @param request 注册请求对象，包含用户名、密码、邮箱、角色和部门信息
     * @return 包含新创建用户信息的响应实体
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody RegisterRequest request) {
        User user = authService.createUser(
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                UserRole.valueOf(request.getRole()),
                request.getDepartment()
        );
        return ResponseEntity.ok(ApiResponse.success(user, "User created successfully"));
    }

    /**
     * 登录请求数据类
     *
     * <p>封装用户登录所需的凭据信息。</p>
     */
    @Data
    public static class LoginRequest {
        /** 用户名 */
        private String username;
        /** 密码 */
        private String password;
    }

    /**
     * 刷新令牌请求数据类
     *
     * <p>封装刷新访问令牌所需的刷新令牌信息。</p>
     */
    @Data
    public static class RefreshTokenRequest {
        /** 刷新令牌 */
        private String refreshToken;
    }

    /**
     * 用户注册请求数据类
     *
     * <p>封装创建新用户账户所需的完整信息。</p>
     */
    @Data
    public static class RegisterRequest {
        /** 用户名 */
        private String username;
        /** 密码 */
        private String password;
        /** 邮箱地址 */
        private String email;
        /** 用户角色 */
        private String role;
        /** 所属部门 */
        private String department;
    }
}