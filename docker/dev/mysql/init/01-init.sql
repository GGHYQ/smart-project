-- 开发环境MySQL初始化脚本示例
-- 创建示例数据库和表

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS smart_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换到开发数据库
USE smart_dev;

-- 设置字符集和排序规则
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_config`
(
    `id`           bigint                                  NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key`   varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '配置键',
    `config_name`  varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '配置名',
    `config_value` varchar(512) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '配置值',
    `description`  varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '配置描述',
    `status`       tinyint                                 NOT NULL DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
    `create_time`  datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`    varchar(16)                             NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`    varchar(16)                             NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`      bigint                                           DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='系统配置表';


CREATE TABLE IF NOT EXISTS `sys_login_log`
(
    `id`          bigint                                 NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_no`     varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '用户code',
    `user_name`   varchar(32) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '用户名',
    `ip`          varchar(32) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT 'IP地址',
    `location`    varchar(64) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '登录地点',
    `browser`     varchar(128) COLLATE utf8mb4_unicode_ci         DEFAULT NULL COMMENT '浏览器',
    `os`          varchar(32) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '操作系统',
    `status`      tinyint                                NOT NULL DEFAULT 0 COMMENT '登录状态（0：失败，1：成功）',
    `msg`         varchar(255) COLLATE utf8mb4_unicode_ci         DEFAULT NULL COMMENT '提示信息',
    `login_time`  datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    `create_time` datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(16)                            NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`   varchar(16)                            NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`     bigint                                          DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_user_no` (`user_no`),
    KEY `idx_login_time` (`login_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='登录日志表';



CREATE TABLE IF NOT EXISTS `sys_resource`
(
    `id`             bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `resource_code`  varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '资源编码',
    `resource_name`  varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '资源名称',
    `resource_type`  tinyint                                                       NOT NULL DEFAULT 1 COMMENT '资源类型（1：菜单，2：按钮，3：API(接口)）',
    `icon`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '图标',
    `component_path` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '组件地址',
    `router_path`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '路由地址',
    `button_mark`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '按钮标识',
    `api_uri`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '接口地址',
    `parent_code`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '父code',
    `sort_order`     int                                                           NOT NULL DEFAULT 0 COMMENT '排序',
    `status`         tinyint                                                       NOT NULL DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
    `meta_info`      varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '元信息(扩展配置)',
    `create_time`    datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`      varchar(16)                                                   NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`      varchar(16)                                                   NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`        bigint                                                                 DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_resource_code` (`resource_code`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='资源表';


CREATE TABLE IF NOT EXISTS `sys_role`
(
    `id`          bigint                                  NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code`   varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '角色名称',
    `role_name`   varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '角色名称',
    `remark`      varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '角色描述',
    `status`      tinyint                                 NOT NULL DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
    `create_time` datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(16)                             NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`   varchar(16)                             NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`     bigint                                  NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='角色表';



CREATE TABLE IF NOT EXISTS `sys_role_permission`
(
    `id`            bigint                                 NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_code`     varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色code',
    `resource_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限编码',
    `create_time`   datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`     varchar(16)                            NOT NULL DEFAULT '' COMMENT '创建人ID',
    `update_by`     varchar(16)                            NOT NULL DEFAULT '' COMMENT '更新人ID',
    `deleted`       bigint                                          DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_resource` (`role_code`, `resource_code`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='角色权限关联表';



CREATE TABLE IF NOT EXISTS `sys_user`
(
    `id`               bigint                                  NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `user_no`          varchar(16) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '账号',
    `user_name`        varchar(32) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '用户名',
    `password`         varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '密码',
    `email`            varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '邮箱',
    `phone`            varchar(16) COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '手机号',
    `avatar`           varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '头像',
    `gender`           tinyint                                 NOT NULL DEFAULT 0 COMMENT '性别（0：未知，1：男，2：女）',
    `status`           tinyint                                 NOT NULL DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
    `last_login_time`  datetime                                         DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip`    varchar(32) COLLATE utf8mb4_unicode_ci           DEFAULT NULL COMMENT '最后登录IP',
    `login_fail_count` tinyint                                 NOT NULL DEFAULT 0 COMMENT '登录失败次数',
    `lock_time`        datetime                                         DEFAULT NULL COMMENT '账户锁定时间',
    `remark`           varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '备注',
    `super_admin_flag` tinyint                                 NOT NULL DEFAULT 0 COMMENT '是否为超级管理员 0 不是 1 是',
    `create_time`      datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      datetime                                NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`        varchar(16)                             NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`        varchar(16)                             NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`          bigint                                           DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_no` (`user_no`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `uk_username` (`user_name`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 10000000000
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户表';


CREATE TABLE IF NOT EXISTS `sys_user_role`
(
    `id`          bigint                                 NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_no`     varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户code',
    `role_code`   varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色code',
    `create_time` datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime                               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   varchar(16)                            NOT NULL DEFAULT '' COMMENT '创建人',
    `update_by`   varchar(16)                            NOT NULL DEFAULT '' COMMENT '更新人',
    `deleted`     bigint                                          DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_no`, `role_code`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户角色关联表';


# CREATE TABLE IF NOT EXISTS `sys_operation_log`
# (
#     id                 BIGINT AUTO_INCREMENT PRIMARY KEY NOT NULL COMMENT '主键ID',
#     `user_no`          varchar(16) COMMENT '操作用户账号',
#     `user_name`        VARCHAR(32) COMMENT '操作用户名',
#     `operation`        VARCHAR(50) COMMENT '操作类型',
#     `operation_method` VARCHAR(200) COMMENT '请求方法',
#     `params`           TEXT COMMENT '请求参数',
#     `result`           TEXT COMMENT '返回结果',
#     `ip`               VARCHAR(32) COMMENT 'IP地址',
#     `location`         VARCHAR(100) COMMENT '操作地点',
#     `user_agent`       VARCHAR(256) COMMENT '用户代理',
#     `execution_time`   BIGINT                                     DEFAULT 0 COMMENT '执行时间（毫秒）',
#     `status`           TINYINT                                    DEFAULT 1 COMMENT '操作状态（0：失败，1：成功）',
#     `error_msg`        TEXT COMMENT '错误信息',
#     `create_time`      datetime                          NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
#     `update_time`      datetime                          NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
#     `create_by`        varchar(16)                       NOT NULL DEFAULT '' COMMENT '创建人',
#     `update_by`        varchar(16)                       NOT NULL DEFAULT '' COMMENT '更新人',
#     `deleted`          bigint                                     DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，其他：已删除）',
#     KEY idx_user_no (user_no),
#     KEY idx_create_time (create_time)
# ) ENGINE = InnoDB
#   DEFAULT CHARSET = utf8mb4
#   COLLATE = utf8mb4_unicode_ci COMMENT ='操作日志表';


INSERT INTO `sys_config` (`config_key`, `config_name`, `config_value`, `description`, `status`, `create_time`,
                          `update_time`, `deleted`)
VALUES ('system.name', '系统名称', 'Smart Scaffold', '系统名称', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07',
        '0'),
       ('system.version', '系统版本', '1.0.0', '系统版本', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('system.copyright', '版权信息', '© 2024 Smart Scaffold', '版权信息', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0'),
       ('login.max_fail_count', '最大登录失败次数', '5', '最大登录失败次数', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0'),
       ('login.lock_time', '账户锁定时间', '30', '账户锁定时间（分钟）', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0'),
       ('password.min_length', '密码最小长度', '6', '密码最小长度', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07',
        '0'),
       ('password.require_complex', '是否要求复杂密码', 'true', '是否要求复杂密码', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0'),
       ('file.upload.max_size', '上传文件最大值', '10485760', '文件上传最大大小（字节）', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0'),
       ('file.upload.allowed_types', '允许上传的文件类型', '.jpg,.jpeg,.png,.gif,.pdf,.doc,.docx', '允许上传的文件类型',
        '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('cache.expire_time', '缓存过期时间', '3600', '缓存过期时间（秒）', '1', '2025-09-21 15:39:07',
        '2025-09-21 15:39:07', '0');


INSERT INTO `sys_resource` (`resource_code`, `resource_name`, `resource_type`, `icon`, `component_path`, `router_path`,
                            `button_mark`, `api_uri`, `parent_code`, `sort_order`, `status`, `meta_info`, `create_time`,
                            `update_time`, `create_by`, `update_by`, `deleted`)
VALUES ('SYS_MANAGE', '系统管理', '1', '&#xe7b9;', '/index/index', '/system', '', '', '', '1', '1', '',
        '2025-09-26 21:02:26', '2025-09-28 23:05:03', '', '', '0'),
       ('SYS_USER_MANAGE', '用户管理', '1', '', '/system/user', '/user', '', '', 'SYS_MANAGE', '1', '1', '',
        '2025-09-26 21:02:26', '2025-09-28 23:25:25', '', '', '0'),
       ('SYS_USER_PAGE', '用户列表', '2', '', '', '', 'page', '/system/user/page', 'SYS_USER_MANAGE', '1', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:18:15', '', '', '0'),
       ('SYS_USER_CREATE', '新增用户', '2', '', '', '', 'add', '/system/user/create', 'SYS_USER_MANAGE', '2', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:39', '', '', '0'),
       ('SYS_USER_UPDATE', '修改用户', '2', '', '', '', 'edit', '/system/user/update', 'SYS_USER_MANAGE', '3', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:40', '', '', '0'),
       ('SYS_USER_DELETE', '删除用户', '2', '', '', '', 'delete', '/system/user/delete', 'SYS_USER_MANAGE', '4', '1',
        '', '2025-09-26 21:02:26', '2025-09-27 00:13:41', '', '', '0'),
       ('SYS_ROLE_MANAGE', '角色管理', '1', '', '/system/role', '/role', '', '', 'SYS_MANAGE', '2', '1', '',
        '2025-09-26 21:02:26', '2025-09-28 23:05:11', '', '', '0'),
       ('SYS_ROLE_PAGE', '角色列表', '2', '', '', '', 'page', '/system/role/page', 'SYS_ROLE_MANAGE', '1', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:19:02', '', '', '0'),
       ('SYS_ROLE_CREATE', '新增角色', '2', '', '', '', 'add', '/system/role/create', 'SYS_ROLE_MANAGE', '2', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:44', '', '', '0'),
       ('SYS_ROLE_UPDATE', '修改角色', '2', '', '', '', 'edit', '/system/role/update', 'SYS_ROLE_MANAGE', '3', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:45', '', '', '0'),
       ('SYS_ROLE_DELETE', '删除角色', '2', '', '', '', 'delete', '/system/role/delete', 'SYS_ROLE_MANAGE', '4', '1',
        '', '2025-09-26 21:02:26', '2025-09-27 00:13:46', '', '', '0'),
       ('SYS_MENU_MANAGE', '菜单管理', '1', '', '/system/menu', '/menu', '', '', 'SYS_MANAGE', '2', '1', '',
        '2025-09-26 21:02:26', '2025-09-28 23:05:13', '', '', '0'),
       ('SYS_MENU_LIST', '菜单列表', '2', '', '', '', 'list', '/system/role/list', 'SYS_MENU_MANAGE', '1', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:47', '', '', '0'),
       ('SYS_MENU_CREATE', '新增菜单', '2', '', '', '', 'add', '/system/role/create', 'SYS_MENU_MANAGE', '2', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:47', '', '', '0'),
       ('SYS_MENU_UPDATE', '修改菜单', '2', '', '', '', 'edit', '/system/role/update', 'SYS_MENU_MANAGE', '3', '1', '',
        '2025-09-26 21:02:26', '2025-09-27 00:13:48', '', '', '0'),
       ('SYS_MENU_DELETE', '删除菜单', '2', '', '', '', 'delete', '/system/role/delete', 'SYS_MENU_MANAGE', '4', '1',
        '', '2025-09-26 21:02:26', '2025-09-27 00:13:49', '', '', '0');


INSERT INTO `sys_role` (`role_code`, `role_name`, `remark`, `status`, `create_time`, `update_time`, `deleted`)
VALUES ('ADMIN', '系统管理员', '拥有系统最高权限', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('USER', '普通用户', '系统普通用户', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('TEST', '测试角色', '用于测试的角色', '1', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0');


INSERT INTO `sys_role_permission` (`role_code`, `resource_code`, `create_time`, `update_time`, `deleted`)
VALUES ('ADMIN', 'SYS_MANAGE', '2025-09-21 15:39:07', '2025-09-27 00:17:54', '0'),
       ('ADMIN', 'SYS_USER_MANAGE', '2025-09-21 15:39:07', '2025-09-27 00:18:01', '0'),
       ('ADMIN', 'SYS_USER_PAGE', '2025-09-21 15:39:07', '2025-09-27 00:18:31', '0'),
       ('ADMIN', 'SYS_USER_CREATE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('ADMIN', 'SYS_USER_UPDATE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('ADMIN', 'SYS_USER_DELETE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('ADMIN', 'SYS_ROLE_MANAGE', '2025-09-21 15:39:07', '2025-09-27 00:19:27', '0'),
       ('ADMIN', 'SYS_ROLE_PAGE', '2025-09-21 15:39:07', '2025-09-27 00:19:21', '0'),
       ('ADMIN', 'SYS_ROLE_CREATE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('ADMIN', 'SYS_ROLE_UPDATE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('ADMIN', 'SYS_ROLE_DELETE', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('USER', 'SYS_USER_PAGE', '2025-09-21 15:39:07', '2025-09-27 00:19:44', '0');


INSERT INTO `sys_user` (`user_no`, `user_name`, `password`, `email`, `phone`, `avatar`, `gender`, `status`,
                        `last_login_time`, `last_login_ip`, `login_fail_count`, `lock_time`, `remark`,
                        `super_admin_flag`, `create_time`, `update_time`, `deleted`)
VALUES ('admin', '管理员', '$2a$12$hyr8T6WvYVuiCknkzKBc4e5jKkSCZZ3MmG4lr39VLj9LjhH4xMxGS', 'admin@example.com',
        '13800138000', '', '0', '1', '2025-09-28 09:30:04', '127.0.0.1', '0', NULL, '', '0', '2025-09-21 15:39:07',
        '2025-09-28 09:30:04', '0'),
       ('testuser', '测试用户', '$2a$12$PYlDeNUba1eYM9ze6iZD/efwdTR0L5GPhziZrh3ZSrJtvD43SvXrO', 'test@example.com',
        '13800138001', '', '0', '1', NULL, NULL, '0', NULL, '', '0', '2025-09-21 15:39:07', '2025-09-24 00:35:46', '0');

INSERT INTO `sys_user_role` (`user_no`, `role_code`, `create_time`, `update_time`, `deleted`)
VALUES ('admin', 'ADMIN', '2025-09-21 15:39:07', '2025-09-21 15:39:07', '0'),
       ('admin', 'USER', '2025-09-21 15:39:07', '2025-09-24 02:01:20', '0');


