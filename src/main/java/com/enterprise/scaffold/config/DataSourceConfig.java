package com.enterprise.scaffold.config;

import com.alibaba.druid.pool.DruidDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据源配置类 - 支持读写分离
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Configuration
public class DataSourceConfig {

    /**
     * 主数据源（写）
     */
    @Bean("masterDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.master")
    @ConditionalOnProperty(name = "spring.datasource.master.url")
    public DataSource masterDataSource() {
        log.info("初始化主数据源（写）");
        return new DruidDataSource();
    }

    /**
     * 从数据源（读）
     */
    @Bean("slaveDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.slave")
    @ConditionalOnProperty(name = "spring.datasource.slave.url")
    public DataSource slaveDataSource() {
        log.info("初始化从数据源（读）");
        return new DruidDataSource();
    }

    /**
     * 动态数据源
     */
    @Bean("dynamicDataSource")
    @Primary
    @ConditionalOnProperty(name = "spring.datasource.master.url")
    public DataSource dynamicDataSource(
            @Qualifier("masterDataSource") DataSource masterDataSource,
            @Qualifier("slaveDataSource") DataSource slaveDataSource) {
        
        DynamicDataSource dynamicDataSource = new DynamicDataSource();
        Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put(DataSourceType.MASTER, masterDataSource);
        
        // 如果从数据源存在，则添加到映射中
        if (slaveDataSource != null) {
            dataSourceMap.put(DataSourceType.SLAVE, slaveDataSource);
        }
        
        dynamicDataSource.setTargetDataSources(dataSourceMap);
        dynamicDataSource.setDefaultTargetDataSource(masterDataSource);
        
        log.info("初始化动态数据源 - 主数据源: {}, 从数据源: {}", 
                masterDataSource != null, slaveDataSource != null);
        return dynamicDataSource;
    }

    /**
     * 动态数据源实现
     */
    public static class DynamicDataSource extends AbstractRoutingDataSource {
        
        @Override
        protected Object determineCurrentLookupKey() {
            String dataSourceType = DataSourceContextHolder.getDataSourceType();
            log.debug("当前数据源类型: {}", dataSourceType);
            return dataSourceType;
        }
    }

    /**
     * 数据源类型枚举
     */
    public enum DataSourceType {
        MASTER("master"),
        SLAVE("slave");

        private final String type;

        DataSourceType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }
    }

    /**
     * 数据源上下文持有者
     */
    public static class DataSourceContextHolder {

        private static final ThreadLocal<String> CONTEXT_HOLDER = new ThreadLocal<>();

        /**
         * 设置数据源类型
         */
        public static void setDataSourceType(String dataSourceType) {
            CONTEXT_HOLDER.set(dataSourceType);
        }

        /**
         * 获取数据源类型
         */
        public static String getDataSourceType() {
            String dataSourceType = CONTEXT_HOLDER.get();
            return dataSourceType != null ? dataSourceType : DataSourceType.MASTER.getType();
        }

        /**
         * 清除数据源类型
         */
        public static void clearDataSourceType() {
            CONTEXT_HOLDER.remove();
        }
    }
}