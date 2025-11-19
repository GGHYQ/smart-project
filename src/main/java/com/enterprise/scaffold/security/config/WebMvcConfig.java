package com.enterprise.scaffold.security.config;

import com.enterprise.scaffold.interceptor.AdminPermissionInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author hu
 * @version 1.0
 * @description mvc 相关配置
 * @date 2025/10/20 22:42:23
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Resource
    private AdminPermissionInterceptor adminPermissionInterceptor;

    /**
     * 权限校验白名单
     */
    public static final String[] PERMISSION_WHITELIST = {
            "/swagger-ui/**",
            "/swagger-ui/index.html",
            "/swagger-ui.html",
            "/swagger-ui.html/**",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/doc.html",
    };


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminPermissionInterceptor)
                .excludePathPatterns(PERMISSION_WHITELIST)
                .addPathPatterns("/**");
    }

//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        registry.addResourceHandler("doc.html").addResourceLocations("classpath:/META-INF/resources/");
//        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
//    }
}
