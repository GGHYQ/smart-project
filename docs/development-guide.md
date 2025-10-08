# 开发指南

## 环境准备

### 系统要求

- **操作系统**: Windows 10+, macOS 10.15+, Linux (Ubuntu 18.04+, CentOS 7+)
- **Java**: JDK 17 或更高版本
- **Maven**: 3.8.0 或更高版本
- **Docker**: 20.10.0 或更高版本
- **Docker Compose**: 2.0.0 或更高版本

### IDE 推荐

- **IntelliJ IDEA**: 2022.1+ (推荐Ultimate版本)
- **VS Code**: 最新版本 + Java扩展包

### 必备插件

#### IntelliJ IDEA 插件
- Lombok
- MyBatis X
- Docker
- Database Navigator
- SonarLint

#### VS Code 插件
- Extension Pack for Java
- Spring Boot Extension Pack
- Docker

## 项目结构说明

### 代码分层架构

```
com.enterprise.scaffold/
├── controller/          # 控制器层 - 处理HTTP请求，参数校验，调用Service
├── service/            # 业务逻辑层 - 核心业务处理，事务管理，调用Manager
├── manager/            # 管理层 - 数据聚合、缓存策略、基础数据处理
├── mapper/             # 数据访问层 - 数据库操作，SQL执行
├── entity/             # 实体层 - 数据模型定义
├── config/             # 配置层 - 系统配置
├── security/           # 安全层 - 认证授权
├── common/             # 公共层 - 通用组件
│   ├── annotation/     # 自定义注解
│   ├── aspect/         # AOP切面
│   ├── exception/      # 异常处理
│   ├── message/        # 消息队列
│   ├── page/          # 分页组件
│   └── result/        # 统一响应
└── utils/             # 工具层 - 通用工具
```

#### 各层职责说明

##### Controller层
- 处理HTTP请求和响应
- 参数校验和类型转换
- 调用Service层方法
- 统一异常处理
- API文档注解

##### Service层
- 核心业务逻辑处理
- 事务管理和控制
- 复杂业务流程编排
- 调用Manager层方法
- 业务规则校验

##### Manager层
- 数据聚合和组装
- 缓存策略管理
- 基础数据处理逻辑
- 多数据源聚合
- 调用Mapper层方法

##### Mapper层
- 数据库CRUD操作
- SQL语句执行
- 数据持久化
- 数据源访问

### 命名规范

#### 包命名
- 全小写字母
- 使用点号分隔
- 体现功能模块

#### 类命名
- 使用PascalCase（首字母大写的驼峰命名）
- 具有描述性
- 按功能添加后缀：
  - Controller: `UserController`
  - Service: `UserService`
  - Mapper: `UserMapper`
  - Entity: `User`
  - Config: `RedisConfig`

#### 方法命名
- 使用camelCase（首字母小写的驼峰命名）
- 动词开头，具有描述性
- 常用前缀：
  - get/find: 查询
  - save/create: 保存/创建
  - update/modify: 更新
  - delete/remove: 删除
  - check/validate: 校验

#### 变量命名
- 使用camelCase
- 具有描述性
- 避免使用单字母变量（除了循环计数器）

#### 常量命名
- 全大写字母
- 下划线分隔
- 例如：`MAX_RETRY_COUNT`

## 开发环境搭建

### 1. 克隆项目

```bash
git clone https://github.com/enterprise/smart-scaffold.git
cd smart-scaffold
```

### 2. 导入IDE

#### IntelliJ IDEA
1. 打开 IntelliJ IDEA
2. 选择 "Open or Import"
3. 选择项目根目录
4. 选择 "Import project from external model" > "Maven"
5. 使用默认设置完成导入

#### VS Code
1. 打开 VS Code
2. 选择 "File" > "Open Folder"
3. 选择项目根目录
4. VS Code会自动识别Java项目

### 3. 配置项目

#### 3.1 修改项目配置
编辑 `project-config.properties` 文件，根据需要修改项目名称、包名等配置。

#### 3.2 环境变量配置
创建 `.env` 文件（开发环境可选）：

```bash
# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=scaffold
DB_PASSWORD=scaffold123

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379

# Kafka配置
KAFKA_SERVERS=localhost:9092
```

### 4. 启动开发环境

#### 使用一键启动脚本（推荐）
```bash
./scripts/quick-start.sh
```

#### 手动启动
```bash
# 启动依赖服务
docker-compose up -d mysql redis kafka

# 等待服务启动完成
sleep 30

# 启动应用
mvn spring-boot:run
```

## 开发规范

### 代码规范

#### 1. 阿里巴巴Java开发手册
项目遵循阿里巴巴Java开发手册，建议开发者熟读并遵守。

#### 2. 注释规范

##### 类注释
```java
/**
 * 用户服务类
 * 负责用户相关的业务逻辑处理
 * 
 * @author 张三
 * @version 1.0.0
 * @since 2024-01-01
 */
public class UserService {
}
```

##### 方法注释
```java
/**
 * 根据用户ID查询用户信息
 * 
 * @param userId 用户ID，不能为空
 * @return 用户信息，如果用户不存在则返回null
 * @throws BusinessException 当用户ID格式不正确时
 */
public User getUserById(Long userId) {
}
```

#### 3. 异常处理

##### 自定义业务异常
```java
// 抛出业务异常
throw new BusinessException(ResultCode.USER_NOT_FOUND);

// 带自定义消息的业务异常
throw new BusinessException("用户名已存在");
```

##### 全局异常处理
所有异常都会被 `GlobalExceptionHandler` 捕获并统一处理，返回标准格式的错误响应。

#### 4. 日志规范

##### 日志级别使用
- **DEBUG**: 调试信息，仅在开发环境使用
- **INFO**: 一般信息，如方法执行、状态变更
- **WARN**: 警告信息，如配置问题、降级处理
- **ERROR**: 错误信息，如异常、失败场景

##### 日志格式
```java
// 正确的日志格式
log.info("用户登录成功 - 用户ID: {}, IP: {}", userId, ipAddress);

// 错误处理
log.error("用户登录失败 - 用户名: {}, 错误: {}", username, e.getMessage(), e);
```

### API设计规范

#### 1. RESTful API设计

##### URL设计
```
GET    /api/users          # 获取用户列表
GET    /api/users/{id}     # 获取特定用户
POST   /api/users          # 创建用户
PUT    /api/users/{id}     # 更新用户
DELETE /api/users/{id}     # 删除用户
```

##### 统一响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1640995200000
}
```

#### 2. 接口文档

使用 `@Operation`、`@Parameter`、`@Schema` 等注解完善接口文档：

```java
@Operation(summary = "创建用户", description = "创建新的用户账户")
@PostMapping("/users")
public Result<User> createUser(@Valid @RequestBody CreateUserRequest request) {
    // 实现代码
}
```

### 数据库设计规范

#### 1. 表设计规范

##### 表命名
- 使用小写字母和下划线
- 表名要有意义，体现业务含义
- 系统表使用 `sys_` 前缀
- 业务表使用模块前缀

##### 字段命名
- 使用小写字母和下划线
- 主键统一使用 `id`
- 外键使用 `表名_id` 格式
- 布尔字段使用 `is_` 前缀
- 时间字段使用 `_time` 后缀

##### 必备字段
每个业务表都应包含以下字段：
```sql
id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
create_by   BIGINT       COMMENT '创建人ID',
update_by   BIGINT       COMMENT '更新人ID',
deleted     TINYINT      DEFAULT 0 COMMENT '逻辑删除标志（0：未删除，1：已删除）',
version     INT          DEFAULT 1 COMMENT '版本号（乐观锁）'
```

#### 2. 索引设计
- 主键自动创建聚簇索引
- 外键字段创建普通索引
- 经常用于查询条件的字段创建索引
- 组合索引遵循最左前缀原则

### 缓存使用规范

#### 1. Redis Key设计
```
模块:功能:参数
例如：
user:info:123        # 用户信息
user:list:page:1     # 用户列表第1页
config:system        # 系统配置
```

#### 2. 缓存注解使用
```java
@Cacheable(value = "user", key = "#userId")
public User getUserById(Long userId) {
    return userMapper.selectById(userId);
}

@CacheEvict(value = "user", key = "#user.id")
public User updateUser(User user) {
    userMapper.updateById(user);
    return user;
}
```

## 测试指南

### 单元测试

#### 测试类命名
- 测试类名 = 被测试类名 + Test
- 例如：`UserServiceTest`

#### 测试方法命名
- 方法名_测试场景_期望结果
- 例如：`getUserById_UserExists_ReturnUser`

#### 测试示例
```java
@SpringBootTest
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void getUserById_UserExists_ReturnUser() {
        // Given
        Long userId = 1L;
        
        // When
        User result = userService.getUserById(userId);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
    }
}
```

### 集成测试

使用 TestContainers 进行集成测试：

```java
@SpringBootTest
@Testcontainers
class UserControllerIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    @Test
    void createUser_ValidRequest_ReturnCreatedUser() {
        // 测试代码
    }
}
```

## 部署指南

### 开发环境部署

```bash
# 使用一键启动
./scripts/quick-start.sh

# 选择开发环境
```

### 生产环境部署

```bash
# 1. 准备配置文件
cp .env.prod.example .env.prod
vim .env.prod  # 修改密码等敏感信息

# 2. 启动生产环境
./scripts/manage.sh start -e prod

# 3. 健康检查
./scripts/manage.sh health -e prod
```

### 监控和维护

#### 日志查看
```bash
# 查看应用日志
./scripts/manage.sh logs -s app -f

# 查看特定容器日志
./scripts/docker-manager.sh logs mysql -f
```

#### 性能监控
- 访问 `/api/monitor/metrics` 查看系统指标
- 访问 `/actuator/health` 查看健康状态
- 使用 Prometheus + Grafana 进行可视化监控

## 常见问题

### 1. 启动失败

**问题**: Docker容器启动失败
**解决方案**: 
- 检查端口是否被占用
- 检查Docker服务是否正常运行
- 查看容器日志排查具体错误

### 2. 数据库连接失败

**问题**: 应用无法连接数据库
**解决方案**:
- 检查数据库容器是否正常运行
- 检查数据库配置信息是否正确
- 检查网络连接是否正常

### 3. Redis连接失败

**问题**: 应用无法连接Redis
**解决方案**:
- 检查Redis容器是否正常运行
- 检查Redis配置信息是否正确
- 检查防火墙设置

### 4. Kafka消息发送失败

**问题**: Kafka消息发送失败
**解决方案**:
- 检查Kafka集群是否正常运行
- 检查Zookeeper是否正常运行
- 检查Topic是否已创建

## 最佳实践

### 1. 代码质量
- 定期进行代码Review
- 使用SonarQube进行代码质量检查
- 保持测试覆盖率在80%以上

### 2. 安全考虑
- 敏感信息使用环境变量
- 定期更新依赖版本
- 使用HTTPS进行数据传输
- 实施访问控制和权限管理

### 3. 性能优化
- 合理使用缓存
- 优化数据库查询
- 使用连接池
- 实施分页查询

### 4. 运维监控
- 配置日志聚合
- 设置监控告警
- 定期备份数据
- 制定灾难恢复计划