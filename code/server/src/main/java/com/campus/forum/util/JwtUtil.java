package com.campus.forum.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成Token
     */
    public String generateToken(Long userId, String username, String type) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("type", type); // admin 或 user
        return createToken(claims);
    }

    /**
     * 创建Token
     */
    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, secret.getBytes())
                .compact();
    }

    /**
     * 从Token中获取Claims
     */
    public Claims getClaimsFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secret.getBytes())
                    .parseClaimsJws(token)
                    .getBody();
            return claims;
        } catch (Exception e) {
            System.err.println("Token解析失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 从Token中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims != null) {
                // 尝试多种可能的字段名
                Object userIdObj = claims.get("userId");
                if (userIdObj == null) {
                    userIdObj = claims.get("user_id");
                }
                
                if (userIdObj != null) {
                    try {
                        Long userId;
                        if (userIdObj instanceof Long) {
                            userId = (Long) userIdObj;
                        } else if (userIdObj instanceof Integer) {
                            userId = ((Integer) userIdObj).longValue();
                        } else if (userIdObj instanceof Number) {
                            userId = ((Number) userIdObj).longValue();
                        } else {
                            // 尝试字符串转换
                            String userIdStr = userIdObj.toString();
                            userId = Long.parseLong(userIdStr);
                        }
                        return userId;
                    } catch (NumberFormatException e) {
                        System.err.println("JwtUtil.getUserIdFromToken - 数字格式转换失败: " + userIdObj);
                        e.printStackTrace();
                        return null;
                    } catch (Exception e) {
                        System.err.println("JwtUtil.getUserIdFromToken - 转换异常: " + e.getMessage());
                        e.printStackTrace();
                        return null;
                    }
                } else {
                    System.err.println("JwtUtil.getUserIdFromToken - Token中未找到userId字段，所有字段: " + claims.keySet());
                }
            } else {
                System.err.println("JwtUtil.getUserIdFromToken - Claims为null，无法获取userId");
            }
        } catch (Exception e) {
            System.err.println("JwtUtil.getUserIdFromToken - 异常: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("username").toString();
        }
        return null;
    }

    /**
     * 从Token中获取类型
     */
    public String getTypeFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("type").toString();
        }
        return null;
    }

    /**
     * 验证Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                System.err.println("Token验证失败：claims为null");
                return false;
            }
            boolean expired = isTokenExpired(claims);
            if (expired) {
                System.err.println("Token验证失败：token已过期");
                return false;
            }
            return true;
        } catch (Exception e) {
            System.err.println("Token验证异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 判断Token是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        Date expiration = claims.getExpiration();
        return expiration.before(new Date());
    }
}
