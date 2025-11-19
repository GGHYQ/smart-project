package com.enterprise.scaffold.security.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SaToken配置类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    // 校验接口权限

    /**
     * 注册Sa-Token拦截器，打开注解式鉴权功能
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册Sa-Token拦截器，定义详细认证规则
//        registry.addInterceptor(new SaInterceptor(handler -> {
//            // 指定一条match规则
//            SaRouter
//                .match("/**")                           // 拦截的path列表，可以写多个
//                .notMatch("/api/auth/login")            // 排除掉的path列表，可以写多个
//                .notMatch("/api/auth/logout")            // 排除掉的path列表，可以写多个
//                .notMatch("/api/auth/register")         // 排除注册接口
//                .notMatch("/api/health/**")             // 排除健康检查接口
//                .notMatch("/actuator/**")               // 排除监控端点
//                .notMatch("/monitor/metrics/**")        // 排除监控端点
//                .notMatch("/swagger-ui*/**")             // 排除swagger文档
//                .notMatch("/swagger-ui")             // 排除swagger文档
//                .notMatch("/v3/api-docs*/**")            // 排除api文档
//                .notMatch("/druid/**")                  // 排除druid监控
//                .notMatch("/error")                     // 排除错误页面
//                .notMatch("/static/favicon.ico")               // 排除图标
//                .notMatch("/static/**")                 // 排除静态资源
//                .check(r -> StpUtil.checkLogin() );     // 执行认证函数
//        })).addPathPatterns("/**");
    }
}