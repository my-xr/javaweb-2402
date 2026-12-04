package com.gzu.ctts.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册登录拦截器
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    //    private final LoginInterceptor loginInterceptor;
//
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(loginInterceptor)
//                .addPathPatterns("/**")          // 拦截所有路径
//                .excludePathPatterns(            // 排除路径（放行）
//                        "/users/login",        // 登录
//                        "/users/register",     // 注册
//                        "/doc.html",              // Knife4j 文档入口
//                        "/swagger-ui/**",         // Swagger UI
//                        "/v3/api-docs/**",        // OpenAPI 3 文档
//                        "/webjars/**",            // 静态资源（Knife4j 依赖）
//                        "/favicon.ico",           // 图标
//                        "/error"                  // Spring Boot 错误页
//                )
//                .order(1);                        // 拦截器顺序（多个拦截器时）
//    }
// 注册拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")
                .excludePathPatterns("/users/login");
    }
}