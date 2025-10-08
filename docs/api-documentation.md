# API文档

## 接口概览

Smart Scaffold 提供完整的RESTful API，支持用户管理、认证授权、系统监控等功能。

### 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: Bearer Token (JWT)
- **请求格式**: JSON
- **响应格式**: JSON

### 统一响应格式

所有API响应都遵循统一的格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1640995200000
}
```

### 状态码说明

| 状态码 | 说明 | 备注 |
|--------|------|------|
| 200 | 成功 | 请求处理成功 |
| 400 | 请求参数错误 | 参数格式、类型错误 |
| 401 | 未授权 | 需要登录或token无效 |
| 403 | 禁止访问 | 权限不足 |
| 404 | 资源不存在 | 请求的资源不存在 |
| 500 | 系统异常 | 服务器内部错误 |

## 认证接口

### 用户登录

**接口地址**: `POST /auth/login`

**请求参数**:
```json
{
  "username": "admin",
  "password": "admin123",
  "captcha": "1234",
  "captchaId": "uuid-xxxx",
  "rememberMe": false
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "refresh_uuid-xxxx",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "超级管理员",
      "email": "admin@scaffold.com",
      "avatar": "http://example.com/avatar.jpg",
      "permissions": ["user:read", "user:write"],
      "roles": ["admin"]
    }
  },
  "timestamp": 1640995200000
}
```

### 用户登出

**接口地址**: `POST /auth/logout`

**请求头**:
```
Authorization: Bearer <access_token>
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 刷新令牌

**接口地址**: `POST /auth/refresh`

**请求参数**:
```json
{
  "refreshToken": "refresh_uuid-xxxx"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "令牌刷新成功",
  "data": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "timestamp": 1640995200000
}
```

### 获取当前用户信息

**接口地址**: `GET /auth/me`

**请求头**:
```
Authorization: Bearer <access_token>
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取用户信息成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "超级管理员",
    "email": "admin@scaffold.com",
    "avatar": "http://example.com/avatar.jpg",
    "permissions": ["user:read", "user:write"],
    "roles": ["admin"]
  },
  "timestamp": 1640995200000
}
```

## 健康检查接口

### 系统健康检查

**接口地址**: `GET /health/check`

**响应示例**:
```json
{
  "code": 200,
  "message": "系统运行正常",
  "data": {
    "status": "UP",
    "timestamp": "2024-01-01T12:00:00",
    "application": "smart-scaffold",
    "version": "1.0.0"
  },
  "timestamp": 1640995200000
}
```

### 就绪检查

**接口地址**: `GET /health/ready`

**响应示例**:
```json
{
  "code": 200,
  "message": "系统就绪",
  "data": {
    "status": "READY",
    "timestamp": "2024-01-01T12:00:00"
  },
  "timestamp": 1640995200000
}
```

### 存活检查

**接口地址**: `GET /health/live`

**响应示例**:
```json
{
  "code": 200,
  "message": "系统存活",
  "data": {
    "status": "ALIVE",
    "timestamp": "2024-01-01T12:00:00"
  },
  "timestamp": 1640995200000
}
```

## 监控接口

### 获取系统监控指标

**接口地址**: `GET /monitor/metrics`

**响应示例**:
```json
{
  "code": 200,
  "message": "获取监控指标成功",
  "data": {
    "memory": {
      "heapUsed": "256 MB",
      "heapMax": "1024 MB",
      "heapUsage": "25.00%",
      "nonHeapUsed": "128 MB"
    },
    "system": {
      "availableProcessors": 8,
      "systemLoadAverage": 0.5,
      "osName": "Mac OS X",
      "osVersion": "12.6"
    },
    "threads": {
      "totalStarted": 50,
      "current": 25,
      "peak": 30,
      "daemon": 20
    },
    "uptime": "2天 5小时 30分钟",
    "application": {
      "name": "smart-scaffold",
      "version": "1.0.0",
      "javaVersion": "17.0.2",
      "springBootVersion": "3.2.0"
    },
    "requests": {
      "totalRequests": 1000,
      "averageResponseTime": "50.5 ms"
    }
  },
  "timestamp": 1640995200000
}
```

### 获取应用状态

**接口地址**: `GET /monitor/status`

**响应示例**:
```json
{
  "code": 200,
  "message": "获取应用状态成功",
  "data": {
    "status": "UP",
    "timestamp": 1640995200000,
    "health": "UP",
    "healthDetails": {
      "memory": "25.0%",
      "cpu": "15.5%",
      "uptime": "2天 5小时 30分钟"
    },
    "memoryUsage": 25.0,
    "cpuUsage": 15.5
  },
  "timestamp": 1640995200000
}
```

## 错误响应示例

### 参数验证错误

```json
{
  "code": 3003,
  "message": "用户名长度必须在2-20之间, 密码不能为空",
  "data": null,
  "timestamp": 1640995200000
}
```

### 认证失败

```json
{
  "code": 2001,
  "message": "用户名或密码错误",
  "data": null,
  "timestamp": 1640995200000
}
```

### 权限不足

```json
{
  "code": 2008,
  "message": "权限不足",
  "data": null,
  "timestamp": 1640995200000
}
```

### 系统异常

```json
{
  "code": 500,
  "message": "系统异常",
  "data": null,
  "timestamp": 1640995200000
}
```

## 接口测试

### 使用Swagger UI

访问 `http://localhost:8080/swagger-ui.html` 可以查看完整的API文档并进行在线测试。

### 使用Postman

1. 导入Postman集合文件 `docs/postman/Smart-Scaffold-API.json`
2. 设置环境变量：
   - `base_url`: http://localhost:8080/api
   - `access_token`: 登录后获得的访问令牌

### 使用curl命令

#### 登录获取token
```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### 使用token访问受保护的接口
```bash
curl -X GET "http://localhost:8080/api/auth/me" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## 错误码参考

### 认证授权错误 (2xxx)

| 错误码 | 错误信息 | 说明 |
|--------|----------|------|
| 2001 | 登录失败 | 用户名或密码错误 |
| 2002 | 账户被锁定 | 登录失败次数过多 |
| 2003 | 账户被禁用 | 账户状态异常 |
| 2004 | 密码错误 | 密码不正确 |
| 2005 | 密码已过期 | 需要修改密码 |
| 2006 | 令牌无效 | JWT令牌格式错误或已失效 |
| 2007 | 令牌已过期 | JWT令牌过期 |
| 2008 | 权限不足 | 没有访问该资源的权限 |
| 2009 | 验证码错误 | 验证码不正确或已过期 |

### 参数验证错误 (3xxx)

| 错误码 | 错误信息 | 说明 |
|--------|----------|------|
| 3001 | 缺少必要参数 | 必填参数为空 |
| 3002 | 参数类型错误 | 参数类型不匹配 |
| 3003 | 参数格式错误 | 参数格式不正确 |
| 3004 | 参数长度错误 | 参数长度超出限制 |
| 3005 | 参数值超出范围 | 参数值不在有效范围内 |

### 业务错误 (1xxx)

| 错误码 | 错误信息 | 说明 |
|--------|----------|------|
| 1000 | 业务处理失败 | 通用业务错误 |
| 1001 | 数据不存在 | 查询的数据不存在 |
| 1002 | 数据已存在 | 数据重复或冲突 |
| 1003 | 数据异常 | 数据状态异常 |
| 1004 | 操作不被允许 | 当前状态不允许该操作 |
| 1005 | 操作失败 | 操作执行失败 |

## 版本更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 实现用户认证授权
- 实现系统健康检查
- 实现系统监控指标
- 支持Swagger文档