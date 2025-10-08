package com.enterprise.scaffold.utils;

import com.enterprise.scaffold.model.entity.BaseEntity;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 实体类验证工具
 * 验证实体类是否正确继承BaseEntity
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
public class EntityValidator {

    /**
     * 验证实体类是否正确继承BaseEntity
     * 
     * @param entityClass 实体类
     * @return 验证结果
     */
    public static ValidationResult validate(Class<?> entityClass) {
        ValidationResult result = new ValidationResult(entityClass.getSimpleName());
        
        // 检查是否继承BaseEntity
        if (!BaseEntity.class.isAssignableFrom(entityClass)) {
            result.addError("实体类未继承BaseEntity");
            return result;
        }
        
        // 检查必要字段
        checkRequiredFields(entityClass, result);
        
        log.info("实体类验证完成: {} - 结果: {}", entityClass.getSimpleName(), 
                result.isValid() ? "通过" : "失败");
        
        return result;
    }
    
    /**
     * 检查必要字段
     */
    private static void checkRequiredFields(Class<?> entityClass, ValidationResult result) {
        String[] requiredFields = {"id", "createTime", "updateTime", "createBy", "updateBy", "deleted", "version"};
        
        for (String fieldName : requiredFields) {
            Field field = findField(entityClass, fieldName);
            if (field == null) {
                result.addError("缺少字段: " + fieldName);
            } else {
                validateFieldType(field, fieldName, result);
            }
        }
    }
    
    /**
     * 递归查找字段
     */
    private static Field findField(Class<?> clazz, String fieldName) {
        while (clazz != null && clazz != Object.class) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }
    
    /**
     * 验证字段类型
     */
    private static void validateFieldType(Field field, String fieldName, ValidationResult result) {
        Class<?> fieldType = field.getType();
        
        switch (fieldName) {
            case "id", "createBy", "updateBy" -> {
                if (fieldType != Long.class && fieldType != long.class) {
                    result.addError(fieldName + " 字段类型应为Long，当前为: " + fieldType.getSimpleName());
                }
            }
            case "createTime", "updateTime" -> {
                if (fieldType != LocalDateTime.class) {
                    result.addError(fieldName + " 字段类型应为LocalDateTime，当前为: " + fieldType.getSimpleName());
                }
            }
            case "deleted", "version" -> {
                if (fieldType != Integer.class && fieldType != int.class) {
                    result.addError(fieldName + " 字段类型应为Integer，当前为: " + fieldType.getSimpleName());
                }
            }
        }
    }
    
    /**
     * 验证结果类
     */
    public static class ValidationResult {
        private final String entityName;
        private final List<String> errors = new ArrayList<>();
        
        public ValidationResult(String entityName) {
            this.entityName = entityName;
        }
        
        public void addError(String error) {
            errors.add(error);
        }
        
        public boolean isValid() {
            return errors.isEmpty();
        }
        
        public String getEntityName() {
            return entityName;
        }
        
        public List<String> getErrors() {
            return new ArrayList<>(errors);
        }
        
        @Override
        public String toString() {
            if (isValid()) {
                return String.format("实体[%s]: 验证通过", entityName);
            } else {
                return String.format("实体[%s]: 验证失败 - %s", entityName, String.join("; ", errors));
            }
        }
    }
}