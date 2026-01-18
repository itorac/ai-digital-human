package com.ai.digital.common.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

@Slf4j
@Configuration
@ConditionalOnWebApplication
public class JWTUtils {


    /**
     * 默认过期时间：30 分钟（毫秒）
     */
    public static final long DEFAULT_EXPIRATION_MILLIS = 30 * 60 * 1000L; // 30 分钟


    /**
     * 写死的密钥（必须 ≥ 32 字节 = 256 位）
     * 请务必修改为你自己的长密钥！
     */
    private static final String SECURITY_KEY_STRING = "my-very-strong-32-byte-secret-key-123"; // ← 必须 ≥32 字符！

    /**
     * 预生成的 SecretKey（线程安全）
     */
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
            SECURITY_KEY_STRING.getBytes(StandardCharsets.UTF_8)
    );


    /**
     * 创建默认过期时间的 Token（30分钟）
     */
    public static String create(String subject) {
        return create(subject, DEFAULT_EXPIRATION_MILLIS);
    }

    /**
     * 创建 JWT Token
     *
     * @param subject          用户标识（如用户ID）
     * @param expirationMillis 过期时间（毫秒），<=0 表示永不过期（不推荐）
     * @return JWT 字符串
     */
    public static String create(String subject, long expirationMillis) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        String jti = java.util.UUID.randomUUID().toString();
        JwtBuilder builder = Jwts.builder()
                .id(jti)                          // JWT ID
                .issuedAt(issuedAt)               // 签发时间
                .issuer("aijava")                  // 签发者
                .subject(subject)                 // 主体（通常是用户ID）
                .signWith(SECRET_KEY);            // 使用 HS256 签名
        if (expirationMillis > 0) {
            Date expiration = new Date(now + expirationMillis);
            builder.expiration(expiration);       // 设置过期时间
        }
        return builder.compact();
    }


    /**
     * 解析并验证 JWT Token（校验签名 + 是否过期）
     *
     * @param token JWT 字符串
     * @return Claims 载荷信息
     * @throws ExpiredJwtException      Token 已过期
     * @throws MalformedJwtException    Token 格式错误
     * @throws IllegalArgumentException 其他非法参数
     */
    public static Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 判断 Token 是否有效（未过期 + 签名正确）
     */
    public static boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }

    /**
     * 刷新 Token：从旧 Token 提取 subject 和原始有效期，重新签发新 Token
     *
     * @param oldToken 旧的 JWT Token
     * @return 新的 JWT Token，失败返回 null
     */
    public static String refresh(String oldToken) {
        if (!isValid(oldToken)) {
            log.warn("Old token is invalid!");
            return null;
        }
        // 手动解析 payload（不验证，仅提取信息）
        String[] parts = oldToken.split("\\.");
        if (parts.length != 3) {
            log.warn("parts.length is not equal 3 !");
            return null;
        }
        try {
            // Base64URL 解码 payload
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(decoded, StandardCharsets.UTF_8);
            // 提取 subject 和 exp/iat
            String subject = extractField(payloadJson, "sub");
            Long exp = extractLongField(payloadJson, "exp");
            Long iat = extractLongField(payloadJson, "iat");
            if (subject == null) {
                log.warn("subject is null");
                return null;
            }
            long expirationMillis = DEFAULT_EXPIRATION_MILLIS;
            if (exp != null && iat != null) {
                expirationMillis = (exp - iat) * 1000; // 转为毫秒
            }
            String newToken = create(subject, expirationMillis);
            log.error("jwt newToken:{}", newToken);
            return newToken;
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 从 JSON 字符串中提取字段sub
     *
     * @param json 参数
     * @param key  key
     * @return String
     */
    private static String extractField(String json, String key) {
        int start = json.indexOf("\"" + key + "\":");
        if (start == -1) return null;
        start = json.indexOf(":", start) + 1;
        int end = json.indexOf(",", start);
        if (end == -1) end = json.indexOf("}", start);
        if (end == -1) return null;
        String value = json.substring(start, end).trim();
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return null;
    }

    /**
     * 从 JSON 字符串中提取字段exp
     *
     * @param json 参数
     * @param key  key
     * @return String
     */
    private static Long extractLongField(String json, String key) {
        String value = extractField(json, key);
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            log.error(e.getMessage());
            return null;
        }
    }

    // ================== 测试用 main 方法 ==================
    public static void main(String[] args) {
        // 1. 创建 Token
        String token = JWTUtils.create("100001卍卍admin");
        System.out.println("Generated Token: " + token);

        // 2. 解析 Token
        Claims claims = JWTUtils.parse(token);
        System.out.println("Subject: " + claims.getSubject());
        System.out.println("Issuer: " + claims.getIssuer());
        System.out.println("Expiration: " + claims.getExpiration());

        // 3. 验证有效性
        System.out.println("Is Valid: " + JWTUtils.isValid(token));

        // 4. 刷新 Token
        String newToken = JWTUtils.refresh(token);
        System.out.println("Refreshed Token: " + (newToken != null ? "Success" : "Failed"));
    }

}
