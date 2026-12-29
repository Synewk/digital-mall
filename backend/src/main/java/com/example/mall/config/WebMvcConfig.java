package com.example.mall.config;

import com.example.mall.security.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册 JWT 拦截器。
 * 公开接口（注册、登录、分类、商品浏览）不拦截；
 * 购物车、地址、订单、个人信息、后台管理需要登录。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns(
                        "/api/cart/**",
                        "/api/address/**",
                        "/api/order/**",
                        "/api/user/profile",
                        "/api/admin/**"
                );
    }
}
