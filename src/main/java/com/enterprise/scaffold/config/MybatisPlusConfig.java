package com.enterprise.scaffold.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.IllegalSQLInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis Plus配置类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Configuration
public class MybatisPlusConfig {

    /**
     * MyBatis Plus插件配置
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 乐观锁插件
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        
        // 防止全表更新与删除插件
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        
        // 违法SQL拦截器
//        interceptor.addInnerInterceptor(new IllegalSQLInnerInterceptor());

        // 分页插件
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInnerInterceptor.setMaxLimit(1000L); // 设置最大单页限制数量
        paginationInnerInterceptor.setOverflow(false); // 设置请求的页面大于最大页后操作
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        
        return interceptor;
    }

    /**
     * 自动填充处理器
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MyMetaObjectHandler();
    }

    /**
     * 自定义自动填充处理器
     */
    public static class MyMetaObjectHandler implements MetaObjectHandler {

        @Override
        public void insertFill(MetaObject metaObject) {
            LocalDateTime now = LocalDateTime.now();
            String userNo = getCurrentUserNo();
            
            // 只有当字段为空时才填充
            if (metaObject.hasSetter("createTime") && metaObject.getValue("createTime") == null) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
            }
            if (metaObject.hasSetter("updateTime") && metaObject.getValue("updateTime") == null) {
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
            }
            if (metaObject.hasSetter("createBy") && metaObject.getValue("createBy") == null) {
                this.strictInsertFill(metaObject, "createBy", String.class, userNo);
            }
            if (metaObject.hasSetter("updateBy") && metaObject.getValue("updateBy") == null) {
                this.strictInsertFill(metaObject, "updateBy", String.class, userNo);
            }
            
            log.debug("插入数据自动填充 - 用户NO: {}, 时间: {}", userNo, now);
        }

        @Override
        public void updateFill(MetaObject metaObject) {
            LocalDateTime now = LocalDateTime.now();
            String userNo = getCurrentUserNo();
            
            // 只有当字段为空时才填充
            if (metaObject.hasSetter("updateTime") && metaObject.getValue("updateTime") == null) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, now);
            }
            if (metaObject.hasSetter("updateBy") && metaObject.getValue("updateBy") == null) {
                this.strictUpdateFill(metaObject, "updateBy", String.class, userNo);
            }
            
            log.debug("更新数据自动填充 - 用户NO: {}, 时间: {}", userNo, now);
        }

        /**
         * 获取当前用户ID
         */
        private String getCurrentUserNo() {
            try {
                if (StpUtil.isLogin()) {
                    return StpUtil.getLoginIdAsString();
                }
            } catch (Exception e) {
                log.debug("获取当前用户账号失败: {}", e.getMessage());
            }
            return ""; // 默认账号为空
        }
    }
}