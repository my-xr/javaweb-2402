package com.gzu.ctts.common.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 功能：生成 Token / 解析 Token / 验证 Token
 * 算法：HS256（HMAC-SHA-256）
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /** 标准 claim：签发时间 */
    public static final String CLAIM_IAT = "iat";
    /** 标准 claim：过期时间 */
    public static final String CLAIM_EXP = "exp";
    /** 私有 claim：用户 ID */
    public static final String CLAIM_USER_ID = "userId";
    /** 私有 claim：用户名 */
    public static final String CLAIM_USERNAME = "username";
    /** 私有 claim：角色（STUDENT / TEACHER / ADMIN） */
    public static final String CLAIM_ROLE = "role";

    @Value("${ctts.jwt.secret}")
    private String secret;

    @Value("${ctts.jwt.expiration}")
    private long expiration;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // 将密钥字符串转为 SecretKey，要求字节数 >= 32
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret 长度不足 32 字节，当前 " + keyBytes.length + " 字节，HS256 要求至少 256 位");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        log.info("JwtUtil 初始化完成，密钥长度 {} 字节", keyBytes.length);
    }

    /**
     * 生成 JWT Token
     *
     * @param userId   用户 ID
     * @param username 用户名
     * @param role     角色（STUDENT / TEACHER / ADMIN）
     * @return JWT 字符串
     */
    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_USERNAME, username);
        claims.put(CLAIM_ROLE, role);

        return Jwts.builder()
                .claims(claims)                          // 自定义声明
                .subject(username)                       // 标准声明 sub
                .issuedAt(now)                           // 标准声明 iat
                .expiration(expiryDate)                  // 标准声明 exp
                .signWith(key)                           // 签名（默认 HS256）
                .compact();
    }

    /**
     * 解析 Token，返回 Claims
     * 若 Token 无效/过期/被篡改，抛出 JwtException
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)                        // 验签密钥
                .build()
                .parseSignedClaims(token)               // 解析并校验签名
                .getPayload();                          // 获取 Claims
    }

    /**
     * 校验 Token 是否有效（签名正确 + 未过期）
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token 已过期: {}", e.getMessage());
        } catch (JwtException e) {
            log.warn("Token 无效: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("Token 为空或格式错误: {}", e.getMessage());
        }
        return false;
    }

    /** 从 Token 中提取 userId */
    public Long getUserId(String token) {
        return parseToken(token).get(CLAIM_USER_ID, Long.class);
    }

    /** 从 Token 中提取 username */
    public String getUsername(String token) {
        return parseToken(token).get(CLAIM_USERNAME, String.class);
    }

    /** 从 Token 中提取 role */
    public String getRole(String token) {
        return parseToken(token).get(CLAIM_ROLE, String.class);
    }

    /** 判断 Token 是否过期（不抛异常，返回 boolean） */
    public boolean isExpired(String token) {
        try {
            Date exp = parseToken(token).getExpiration();
            return exp.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
}
