package com.example.backend.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类
 * <p>
 * 封装 JSON Web Token 的生成、解析与验证逻辑。
 * 使用 HMAC-SHA256 对称签名算法；密钥与过期时间从 application.yml 注入。
 * </p>
 *
 * <b>JWT 结构：</b>
 * 
 * <pre>
 *  Header.Payload.Signature
 *  ├─ Header：声明算法类型（HS256）
 *  ├─ Payload：存储 userId、phone 等非敏感声明（Claims）
 *  └─ Signature：使用 secret 对前两段签名，防止篡改
 * </pre>
 *
 * @author 毕业设计项目
 */
@Slf4j
@Component
public class JwtUtil {

    /** JWT 签名密钥，从 application.yml 中 app.jwt.secret 注入 */
    @Value("${app.jwt.secret}")
    private String secret;

    /** Token 有效时长（秒），从 application.yml 中 app.jwt.expiration 注入 */
    @Value("${app.jwt.expiration}")
    private long expiration;

    /**
     * 根据 secret 字符串构建 SecretKey 对象（HMAC-SHA256 使用）
     *
     * @return HMAC-SHA256 密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 JWT Token
     * <p>
     * 在用户登录成功后调用，将 userId 和 phone 写入 Token 的 Claims。
     * </p>
     *
     * @param userId 用户主键 ID
     * @param phone  用户手机号
     * @return 签名后的 JWT 字符串（形如：eyJhbGci...）
     */
    public String generateToken(Long userId, String phone) {
        Date now = new Date();
        Date expireTime = new Date(now.getTime() + expiration * 1000L);

        return Jwts.builder()
                .subject(String.valueOf(userId)) // 主题：存储用户 ID
                .claim("phone", phone) // 自定义声明：存储手机号
                .issuedAt(now) // 签发时间
                .expiration(expireTime) // 过期时间
                .signWith(getSigningKey()) // 使用 HS256 算法签名
                .compact();
    }

    /**
     * 解析 JWT Token，提取其中的 Claims（载荷数据）
     *
     * @param token JWT 字符串（通常来自请求 Header：Authorization: Bearer xxx）
     * @return Claims 对象（包含 userId、phone、iat、exp 等字段）
     * @throws JwtException Token 无效、过期或签名错误时抛出
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey()) // 验证签名密钥
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中快捷提取用户 ID
     *
     * @param token JWT 字符串
     * @return 用户主键 ID (Long)
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 验证 Token 是否合法（签名正确且未过期）
     *
     * @param token JWT 字符串
     * @return true=合法，false=无效或已过期
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token 已过期：{}", e.getMessage());
        } catch (JwtException e) {
            log.warn("JWT Token 非法：{}", e.getMessage());
        }
        return false;
    }
}
