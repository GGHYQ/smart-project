package com.enterprise.scaffold.utils;

import com.enterprise.scaffold.model.entity.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.PathContainer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 实体验证工具测试
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
public class EntityValidationTest {

    /**
     * 测试所有实体类验证
     */
//    public static void validateAllEntities() {
//        log.info("开始验证所有实体类...");
//
//        Class<?>[] entityClasses = {
//            SysUser.class,
//            UserRole.class,
//            RolePermission.class,
//            LoginLog.class
//        };
//
//        boolean allValid = true;
//
//        for (Class<?> entityClass : entityClasses) {
//            EntityValidator.ValidationResult result = EntityValidator.validate(entityClass);
//            log.info(result.toString());
//
//            if (!result.isValid()) {
//                allValid = false;
//                for (String error : result.getErrors()) {
//                    log.error("  - {}", error);
//                }
//            }
//        }
//
//        if (allValid) {
//            log.info("✅ 所有实体类验证通过！");
//        } else {
//            log.warn("⚠️ 部分实体类验证失败，请检查上述错误信息");
//        }
//    }
    
    /**
     * 测试DDL生成
     */
    public static void testDDLGeneration() {
//        log.info("开始测试DDL生成...");
//
//        // 生成用户表示例
//        String userTableDDL = DDLGeneratorUtil.generateUserTableExample();
//        log.info("生成的用户表DDL:\n{}", userTableDDL);
//
//        // 验证生成的DDL
//        boolean isValid = DDLGeneratorUtil.validateStandardFields(userTableDDL);
//        log.info("DDL验证结果: {}", isValid ? "✅ 通过" : "❌ 失败");
//
//        // 生成简单配置表
//        String configTableDDL = DDLGeneratorUtil.generateSimpleTableDDL(
//            "sys_config",
//            "系统配置表",
//            """
//            config_key VARCHAR(100) NOT NULL COMMENT '配置键',
//            config_value TEXT COMMENT '配置值',
//            description VARCHAR(200) COMMENT '配置描述'"""
//        );
//
//        log.info("生成的配置表DDL:\n{}", configTableDDL);
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }
    
    /**
     * 主方法 - 可以直接运行测试
     */
    public static void main(String[] args) {
//        validateAllEntities();
//        System.out.println("\n" + "=".repeat(50) + "\n");
//        testDDLGeneration();
//        String pw = "user123";
//        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
//        long start = System.currentTimeMillis();
//        System.out.println(encoder.encode(pw));
//        System.out.println(System.currentTimeMillis() - start);
//        System.out.println(BCrypt.checkpw(pw, hashpw));
//        System.out.println(BCrypt.checkpw(pw, encode));
//        System.out.println(encoder.matches(pw, encode));
//        System.out.println(encoder.matches(pw, hashpw));
//        System.out.println(encoder.matches("hhh1234", hashpw));

//        String encode32 = org.springframework.security.crypto.bcrypt.BCrypt.hashpw(pw, org.springframework.security.crypto.bcrypt.BCrypt.gensalt(12));
//        System.out.println(encode32);
//        System.out.println(encoder.matches(pw, encode32));
//
//        List<SysUser> list = new ArrayList<>();
//        list.add(new SysUser());
//        list.add(new SysUser());
//        list.add(new SysUser());
//
//        list.stream().filter(distinctByKey(SysUser::getUserNo)).forEach(System.out::println);

        PathPattern pathPattern = PathPatternParser.defaultInstance.parse("/admin/delete/{id}/aa");
        PathContainer pathContainer = PathContainer.parsePath("/admin/delete/12345");
        System.out.println(pathPattern.matches(pathContainer));

    }
}