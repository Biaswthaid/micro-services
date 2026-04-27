package com.ecommerce.user.config;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.user.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 获取Token
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException("未提供认证Token");
        }
        
        // 提取Token
        String token = authHeader.substring(7);
        
        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException("Token无效或已过期");
        }
        
        // 将用户ID存入请求属性
        Long userId = jwtUtil.getUserIdFromToken(token);
        request.setAttribute("userId", userId);
        
        log.debug("用户 {} 通过认证", userId);
        return true;
    }
}
