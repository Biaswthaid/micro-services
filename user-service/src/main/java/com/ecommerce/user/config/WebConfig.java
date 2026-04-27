package com.ecommerce.user.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    
    private final JwtAuthenticationInterceptor jwtAuthenticationInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加JWT认证拦截器
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns("/api/address/**")  // 地址管理接口需要认证
                .excludePathPatterns(
                        "/api/user/register",      // 注册不需要认证
                        "/api/user/login",         // 登录不需要认证
                        "/api/user/health",        // 健康检查不需要认证
                        "/actuator/**"             // 监控端点不需要认证
                );
    }
}
