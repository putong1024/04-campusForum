package com.campus.forum.filter;

import com.campus.forum.util.JwtUtil;
import com.campus.forum.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 认证过滤器
 * 使用Filter而不是Interceptor，确保在DispatcherServlet之前执行
 */
@Component
@Order(1) // 确保过滤器优先级高
public class AuthFilter implements Filter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        
        // 放行OPTIONS请求
        if ("OPTIONS".equals(method)) {
            chain.doFilter(request, response);
            return;
        }
        
        // 检查是否为排除路径（不需要强制认证的路径）
        boolean isExcluded = isExcludedPath(requestURI);
        
        // 验证Token（如果提供了的话）
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            
            if (token.isEmpty()) {
                if (isExcluded) {
                    // 排除路径，即使token为空也放行
                    chain.doFilter(request, response);
                } else {
                    sendUnauthorizedResponse(httpResponse, "Token不能为空");
                }
                return;
            }
            
            // 验证token
            if (!jwtUtil.validateToken(token)) {
                if (isExcluded) {
                    // 排除路径，即使token无效也放行（不强制认证）
                    chain.doFilter(request, response);
                } else {
                    sendUnauthorizedResponse(httpResponse, "Token无效或已过期，请重新登录");
                }
                return;
            }
            
            // 提取用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String type = jwtUtil.getTypeFromToken(token);
            
            // 确保userId不为null
            if (userId == null) {
                if (isExcluded) {
                    // 排除路径，即使userId为null也放行
                    chain.doFilter(request, response);
                } else {
                    sendUnauthorizedResponse(httpResponse, "Token无效：用户ID为空，请重新登录");
                }
                return;
            }
            
            // 设置用户信息到request和ThreadLocal
            httpRequest.setAttribute("userId", userId);
            if (username != null) {
                httpRequest.setAttribute("username", username);
            }
            if (type != null) {
                httpRequest.setAttribute("userType", type);
            }
            
            // 同时设置到ThreadLocal（主要方案）
            UserContext.setUserId(userId);
            if (username != null) {
                UserContext.setUsername(username);
            }
            if (type != null) {
                UserContext.setUserType(type);
            }
            
            try {
                chain.doFilter(request, response);
            } finally {
                // 请求结束后清除ThreadLocal，防止内存泄漏
                UserContext.clear();
            }
        } else {
            // 未提供token
            if (isExcluded) {
                // 排除路径，允许未登录访问
                chain.doFilter(request, response);
            } else {
                // 需要认证的路径，返回401
                sendUnauthorizedResponse(httpResponse, "未登录或登录已过期，请先登录");
            }
        }
    }
    
    /**
     * 判断路径是否被排除（不需要认证的路径）
     */
    private boolean isExcludedPath(String path) {
        // 移除context-path前缀
        if (path.startsWith("/api")) {
            path = path.substring(4);
        }
        
        // 不需要认证的路径列表
        return path.equals("/admin/login") ||
               path.equals("/user/login") ||
               path.equals("/user/register") ||
               path.startsWith("/uploads/") ||
               path.startsWith("/file/upload/") ||
               path.equals("/section/enabled") ||
               path.equals("/post/page") ||
               (path.startsWith("/post/") && path.matches("/post/\\d+")) || // GET /post/{id}
               path.equals("/comment/page") ||
               path.equals("/lost-found/lost/page") ||
               path.equals("/lost-found/found/page") ||
               (path.startsWith("/lost-found/") && path.matches("/lost-found/\\d+")) ||
               path.equals("/flea-market/page") ||
               (path.startsWith("/flea-market/") && path.matches("/flea-market/\\d+")) ||
               path.equals("/errand/demand/page") ||
               path.equals("/errand/service/page") ||
               (path.startsWith("/errand/") && path.matches("/errand/\\d+")) ||
               path.equals("/group-activity/page") ||
               (path.startsWith("/group-activity/") && path.matches("/group-activity/\\d+")) ||
               path.equals("/study-service/page") ||
               (path.startsWith("/study-service/") && path.matches("/study-service/\\d+")) ||
               path.equals("/campus-notice/calendar") ||
               path.equals("/campus-notice/bus") ||
               path.equals("/campus-notice/map");
    }
    
    /**
     * 发送401未授权响应
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
        response.getWriter().flush();
    }
}
