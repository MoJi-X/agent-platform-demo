package com.agentplatform.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT令牌服务类
 *
 * <p>提供JWT（JSON Web Token）的生成、验证和解析功能。
 * 支持访问令牌和刷新令牌的生成，以及令牌的有效性验证。
 * 使用HS256签名算法确保令牌的安全性。</p>
 *
 * @author Claude Code
 * @version 1.0
 * @since 2026-02-18
 */
@Service
public class JwtTokenService {

    /**
     * JWT签名密钥，从配置文件中读取，默认值为mySecretKey
     */
    @Value("${jwt.secret:mySecretKey}")
    private String secretKey;

    /**
     * JWT令牌过期时间（秒），从配置文件中读取，默认值为86400秒（24小时）
     */
    @Value("${jwt.expiration:86400}")
    private long jwtExpiration;

    /**
     * 从JWT令牌中提取用户名
     *
     * @param token JWT令牌
     * @return 用户名
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 从JWT令牌中提取指定的声明信息
     *
     * @param token JWT令牌
     * @param claimsResolver 声明解析函数
     * @return 解析后的声明值
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 生成JWT访问令牌
     *
     * @param username 用户名
     * @return 生成的JWT令牌
     */
    public String generateToken(String username) {
        return generateToken(new HashMap<>(), username);
    }

    /**
     * 生成带有额外声明的JWT访问令牌
     *
     * @param extraClaims 额外的声明信息
     * @param username 用户名
     * @return 生成的JWT令牌
     */
    public String generateToken(Map<String, Object> extraClaims, String username) {
        return buildToken(extraClaims, username, jwtExpiration);
    }

    /**
     * 生成JWT刷新令牌
     *
     * <p>刷新令牌的过期时间是访问令牌的3倍，提供较长的有效期
     * 以便用户可以通过刷新令牌获取新的访问令牌。</p>
     *
     * @param username 用户名
     * @return 生成的刷新令牌
     */
    public String generateRefreshToken(String username) {
        return buildToken(new HashMap<>(), username, jwtExpiration * 3);
    }

    /**
     * 构建JWT令牌
     *
     * <p>内部方法，用于构建JWT令牌。设置声明、主题、签发时间、
     * 过期时间，并使用HS256算法进行签名。</p>
     *
     * @param extraClaims 额外声明
     * @param username 用户名（作为主题）
     * @param expiration 过期时间（秒）
     * @return 构建好的JWT令牌
     */
    private String buildToken(Map<String, Object> extraClaims, String username, long expiration) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration * 1000))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 验证JWT令牌的有效性
     *
     * <p>检查令牌是否有效，包括验证用户名是否匹配以及令牌是否过期。</p>
     *
     * @param token JWT令牌
     * @param username 期望的用户名
     * @return 如果令牌有效返回true，否则返回false
     */
    public boolean isTokenValid(String token, String username) {
        final String tokenUsername = extractUsername(token);
        return (username.equals(tokenUsername)) && !isTokenExpired(token);
    }

    /**
     * 检查JWT令牌是否已过期
     *
     * @param token JWT令牌
     * @return 如果令牌已过期返回true，否则返回false
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 从JWT令牌中提取过期时间
     *
     * @param token JWT令牌
     * @return 令牌过期时间
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 从JWT令牌中提取所有声明
     *
     * <p>解析JWT令牌并验证签名，然后返回所有的声明信息。</p>
     *
     * @param token JWT令牌
     * @return 包含所有声明的Claims对象
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 获取JWT签名密钥
     *
     * <p>将字符串密钥转换为HMAC-SHA密钥，用于JWT的签名和验证。</p>
     *
     * @return HMAC签名密钥
     */
    private Key getSignInKey() {
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}