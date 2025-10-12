package com.enterprise.scaffold.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应码枚举
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    REQUEST_TIMEOUT(408, "请求超时"),
    CONFLICT(409, "数据冲突"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),
    UNPROCESSABLE_ENTITY(422, "请求数据验证失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    // 服务器错误 5xx
    ERROR(500, "系统异常"),
    BAD_GATEWAY(502, "网关错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),

    // 业务错误码 1xxx
    BUSINESS_ERROR(1000, "业务处理失败"),
    DATA_NOT_FOUND(1001, "数据不存在"),
    DATA_EXISTS(1002, "数据已存在"),
    DATA_ERROR(1003, "数据异常"),
    OPERATION_NOT_ALLOWED(1004, "操作不被允许"),
    OPERATION_FAILED(1005, "操作失败"),
    SQL_INJECTION_RISK(1006, "参数存在SQL注入风险，请联系管理员"),

    // 认证授权错误码 2xxx
    LOGIN_FAILED(2001, "登录失败"),
    ACCOUNT_LOCKED(2002, "账户被锁定"),
    ACCOUNT_DISABLED(2003, "账户不可用"),
    PASSWORD_ERROR(2004, "密码错误"),
    PASSWORD_EXPIRED(2005, "密码已过期"),
    TOKEN_INVALID(2006, "令牌无效"),
    TOKEN_EXPIRED(2007, "令牌已过期"),
    PERMISSION_DENIED(2008, "权限不足"),
    CAPTCHA_ERROR(2009, "验证码错误"),

    // 参数验证错误码 3xxx
    PARAM_MISSING(3001, "缺少必要参数"),
    PARAM_TYPE_ERROR(3002, "参数类型错误"),
    PARAM_FORMAT_ERROR(3003, "参数格式错误"),
    PARAM_LENGTH_ERROR(3004, "参数长度错误"),
    PARAM_RANGE_ERROR(3005, "参数值超出范围"),

    // 文件处理错误码 4xxx
    FILE_NOT_FOUND(4001, "文件不存在"),
    FILE_SIZE_EXCEEDED(4002, "文件大小超出限制"),
    FILE_TYPE_NOT_SUPPORTED(4003, "文件类型不支持"),
    FILE_UPLOAD_FAILED(4004, "文件上传失败"),
    FILE_DOWNLOAD_FAILED(4005, "文件下载失败"),

    // 外部服务错误码 5xxx
    EXTERNAL_SERVICE_ERROR(5001, "外部服务异常"),
    EXTERNAL_SERVICE_TIMEOUT(5002, "外部服务超时"),
    EXTERNAL_SERVICE_UNAVAILABLE(5003, "外部服务不可用"),

    // 缓存错误码 6xxx
    CACHE_ERROR(6001, "缓存操作失败"),
    CACHE_EXPIRED(6002, "缓存已过期"),

    // 消息队列错误码 7xxx
    MQ_SEND_FAILED(7001, "消息发送失败"),
    MQ_CONSUME_FAILED(7002, "消息消费失败"),

    // 数据库错误码 8xxx
    DB_ERROR(8001, "数据库操作失败"),
    DB_CONNECTION_ERROR(8002, "数据库连接失败"),
    DB_TRANSACTION_ERROR(8003, "数据库事务异常"),
    DB_CONSTRAINT_VIOLATION(8004, "数据库约束违反"),

    // 限流熔断错误码 9xxx
    RATE_LIMIT_EXCEEDED(9001, "请求频率超过限制"),
    CIRCUIT_BREAKER_OPEN(9002, "服务熔断"),
    BULK_HEAD_REJECTED(9003, "请求被隔离舱拒绝");

    /**
     * 响应码
     */
    private final Integer code;

    /**
     * 响应消息
     */
    private final String message;
}