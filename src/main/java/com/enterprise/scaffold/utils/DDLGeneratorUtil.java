package com.enterprise.scaffold.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * DDL生成工具
 * 生成符合BaseEntity标准的表结构DDL
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
public class DDLGeneratorUtil {

    /**
     * 生成标准表DDL
     * 
     * @param tableName 表名
     * @param tableComment 表注释
     * @param businessFields 业务字段DDL（不包含逗号结尾）
     * @param uniqueKeys 唯一键索引（可选）
     * @param indexes 普通索引（可选）
     * @return 完整DDL
     */
    public static String generateTableDDL(String tableName, String tableComment, 
                                         String businessFields, String uniqueKeys, String indexes) {
        StringBuilder ddl = new StringBuilder();
        
        // 表头注释
        ddl.append("-- ").append(tableComment).append(" (").append(tableName).append(")\n");
        ddl.append("DROP TABLE IF EXISTS ").append(tableName).append(";\n");
        ddl.append("CREATE TABLE ").append(tableName).append(" (\n");
        
        // 主键
        ddl.append("    id BIGINT NOT NULL COMMENT '主键ID',\n");
        
        // 业务字段
        if (businessFields != null && !businessFields.trim().isEmpty()) {
            // 确保业务字段格式正确
            String[] fields = businessFields.trim().split("\n");
            for (String field : fields) {
                String trimmedField = field.trim();
                if (!trimmedField.isEmpty()) {
                    ddl.append("    ").append(trimmedField);
                    if (!trimmedField.endsWith(",")) {
                        ddl.append(",");
                    }
                    ddl.append("\n");
                }
            }
        }
        
        // 标准BaseEntity字段
        ddl.append("    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',\n");
        ddl.append("    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',\n");
        ddl.append("    create_by BIGINT COMMENT '创建人ID',\n");
        ddl.append("    update_by BIGINT COMMENT '更新人ID',\n");
        ddl.append("    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，1：已删除）',\n");
        ddl.append("    version INT DEFAULT 1 COMMENT '版本号（乐观锁）',\n");
        
        // 主键索引
        ddl.append("    PRIMARY KEY (id),\n");
        
        // 唯一键索引
        if (uniqueKeys != null && !uniqueKeys.trim().isEmpty()) {
            String[] keys = uniqueKeys.trim().split("\n");
            for (String key : keys) {
                String trimmedKey = key.trim();
                if (!trimmedKey.isEmpty()) {
                    ddl.append("    ").append(trimmedKey);
                    if (!trimmedKey.endsWith(",")) {
                        ddl.append(",");
                    }
                    ddl.append("\n");
                }
            }
        }
        
        // 标准索引
        ddl.append("    KEY idx_create_time (create_time),\n");
        ddl.append("    KEY idx_update_time (update_time),\n");
        ddl.append("    KEY idx_create_by (create_by),\n");
        ddl.append("    KEY idx_update_by (update_by),\n");
        ddl.append("    KEY idx_deleted (deleted)");
        
        // 额外索引
        if (indexes != null && !indexes.trim().isEmpty()) {
            ddl.append(",\n");
            String[] indexArray = indexes.trim().split("\n");
            for (int i = 0; i < indexArray.length; i++) {
                String index = indexArray[i].trim();
                if (!index.isEmpty()) {
                    ddl.append("    ").append(index);
                    if (i < indexArray.length - 1) {
                        ddl.append(",");
                    }
                    ddl.append("\n");
                }
            }
        } else {
            ddl.append("\n");
        }
        
        // 表选项
        ddl.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='");
        ddl.append(tableComment).append("';");
        
        log.debug("生成DDL: {}", tableName);
        return ddl.toString();
    }
    
    /**
     * 生成简单表DDL（仅业务字段）
     * 
     * @param tableName 表名
     * @param tableComment 表注释  
     * @param businessFields 业务字段DDL
     * @return DDL
     */
    public static String generateSimpleTableDDL(String tableName, String tableComment, String businessFields) {
        return generateTableDDL(tableName, tableComment, businessFields, null, null);
    }
    
    /**
     * 验证DDL是否包含标准字段
     * 
     * @param ddl DDL语句
     * @return 验证结果
     */
    public static boolean validateStandardFields(String ddl) {
        if (ddl == null || ddl.trim().isEmpty()) {
            return false;
        }
        
        String lowerDdl = ddl.toLowerCase();
        String[] requiredFields = {
            "id bigint",
            "create_time datetime",
            "update_time datetime", 
            "create_by bigint",
            "update_by bigint",
            "deleted tinyint",
            "version int"
        };
        
        for (String field : requiredFields) {
            if (!lowerDdl.contains(field)) {
                log.warn("DDL缺少标准字段: {}", field);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 生成用户表示例
     */
    public static String generateUserTableExample() {
        String businessFields = """
            username VARCHAR(50) NOT NULL COMMENT '用户名',
            password VARCHAR(100) NOT NULL COMMENT '密码',
            nickname VARCHAR(50) COMMENT '昵称',
            email VARCHAR(100) COMMENT '邮箱',
            status TINYINT DEFAULT 1 COMMENT '状态（0：禁用，1：启用）'""";
            
        String uniqueKeys = """
            UNIQUE KEY uk_username (username),
            UNIQUE KEY uk_email (email)""";
            
        String indexes = "KEY idx_status (status)";
        
        return generateTableDDL("sys_user", "用户表", businessFields, uniqueKeys, indexes);
    }
}