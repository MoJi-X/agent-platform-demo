package com.agentplatform.auth.service;

import com.agentplatform.auth.entity.User;
import com.agentplatform.auth.entity.UserRole;
import com.agentplatform.auth.repository.UserRepository;
import com.agentplatform.common.exception.BusinessException;
import com.agentplatform.common.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 认证服务测试类
 *
 * <p>测试AuthService的各种功能，包括用户创建、登录验证等核心业务逻辑。
 * 使用Mockito框架模拟依赖对象，确保单元测试的独立性和可靠性。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
class AuthServiceTest {

    /**
     * 模拟用户数据访问对象
     */
    @Mock
    private UserRepository userRepository;

    /**
     * 模拟密码编码器
     */
    @Mock
    private PasswordEncoder passwordEncoder;

    /**
     * 模拟JWT令牌服务
     */
    @Mock
    private JwtTokenService jwtTokenService;

    /**
     * 注入模拟对象的认证服务对象
     */
    @InjectMocks
    private AuthService authService;

    /**
     * 测试前置设置
     *
     * <p>在每个测试方法执行前初始化模拟对象。</p>
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试成功创建用户
     *
     * <p>验证在提供有效参数的情况下，用户创建功能正常工作，
     * 包括密码加密、数据保存和返回结果的正确性。</p>
     */
    @Test
    void shouldCreateUserSuccessfully() {
        // Given
        String username = "testuser";
        String password = "password";
        String email = "test@example.com";
        UserRole role = UserRole.OPERATOR;
        String department = "IT";

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        // When
        User result = authService.createUser(username, password, email, role, department);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(username, result.getUsername());
        assertEquals(email, result.getEmail());
        assertEquals(role, result.getRole());
        assertEquals(department, result.getDepartment());
        assertEquals("encodedPassword", result.getPassword());

        verify(userRepository).save(any(User.class));
    }

    /**
     * 测试用户名已存在时抛出异常
     *
     * <p>验证当尝试创建用户名已存在的用户时，系统正确抛出业务异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenUsernameExists() {
        // Given
        String username = "existinguser";
        String password = "password";
        String email = "test@example.com";
        UserRole role = UserRole.OPERATOR;
        String department = "IT";

        when(userRepository.existsByUsername(username)).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.createUser(username, password, email, role, department);
        });

        assertEquals(ErrorCode.DUPLICATE_RESOURCE, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Username already exists"));
    }

    /**
     * 测试邮箱已存在时抛出异常
     *
     * <p>验证当尝试创建邮箱已存在的用户时，系统正确抛出业务异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        String username = "testuser";
        String password = "password";
        String email = "existing@example.com";
        UserRole role = UserRole.OPERATOR;
        String department = "IT";

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.createUser(username, password, email, role, department);
        });

        assertEquals(ErrorCode.DUPLICATE_RESOURCE, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Email already exists"));
    }

    /**
     * 测试使用有效凭据成功登录
     *
     * <p>验证在提供正确用户名和密码的情况下，登录功能正常工作，
     * 返回正确的访问令牌和刷新令牌。</p>
     */
    @Test
    void shouldLoginSuccessfullyWithValidCredentials() {
        // Given
        String username = "testuser";
        String password = "password";
        String encodedPassword = "encodedPassword";

        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setPassword(encodedPassword);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, encodedPassword)).thenReturn(true);
        when(jwtTokenService.generateToken(username)).thenReturn("accessToken");
        when(jwtTokenService.generateRefreshToken(username)).thenReturn("refreshToken");

        // When
        var result = authService.login(username, password);

        // Then
        assertNotNull(result);
        assertEquals("accessToken", result.get("access_token"));
        assertEquals("refreshToken", result.get("refresh_token"));
        assertEquals("Bearer", result.get("token_type"));
    }

    /**
     * 测试用户不存在时抛出异常
     *
     * <p>验证当使用不存在的用户名尝试登录时，系统正确抛出未授权异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        String username = "nonexistent";
        String password = "password";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(username, password);
        });

        assertEquals(ErrorCode.UNAUTHORIZED, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Invalid credentials"));
    }

    /**
     * 测试密码错误时抛出异常
     *
     * <p>验证当使用错误密码尝试登录时，系统正确抛出未授权异常。</p>
     */
    @Test
    void shouldThrowExceptionWhenPasswordIncorrect() {
        // Given
        String username = "testuser";
        String password = "wrongpassword";
        String encodedPassword = "encodedPassword";

        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setPassword(encodedPassword);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, encodedPassword)).thenReturn(false);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(username, password);
        });

        assertEquals(ErrorCode.UNAUTHORIZED, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Invalid credentials"));
    }
}