# 企业级Docker容器环境

本项目提供了一套完整的企业级Docker容器环境，支持开发(dev)和生产(prod)两种环境配置，包含MySQL、Redis和Kafka等核心组件。

## 目录结构

```
.
├── dev/                    # 开发环境配置
│   ├── mysql/             # MySQL配置
│   │   ├── conf.d/        # MySQL配置文件目录
│   │   └── init/          # MySQL初始化脚本目录
│   ├── redis/             # Redis配置
│   │   └── redis.conf     # Redis配置文件
│   └── docker-compose.yml # 开发环境Docker Compose配置
├── prod/                  # 生产环境配置
│   ├── mysql/             # MySQL主从复制配置
│   │   ├── master/        # MySQL主库配置
│   │   ├── slave1/        # MySQL从库1配置
│   │   ├── slave2/        # MySQL从库2配置
│   │   └── slave3/        # MySQL从库3配置
│   ├── redis/             # Redis主从哨兵配置
│   │   ├── master/        # Redis主库配置
│   │   ├── slave1/        # Redis从库1配置
│   │   ├── slave2/        # Redis从库2配置
│   │   ├── sentinel1/     # Redis哨兵1配置
│   │   ├── sentinel2/     # Redis哨兵2配置
│   │   └── sentinel3/     # Redis哨兵3配置
│   └── docker-compose.yml # 生产环境Docker Compose配置
├── scripts/               # 管理和维护脚本
│   ├── docker-manager.sh  # 统一管理脚本
│   └── health-check.sh    # 健康检查脚本
└── README.md              # 项目说明文档
```

## 组件说明

### 开发环境 (dev)
- **MySQL 8.0**: 单节点配置，用于开发测试
- **Redis 7.2**: 单节点配置，用于缓存和会话存储
- **Kafka 7.9.x**: KRaft模式单节点配置，不依赖ZooKeeper
- **Kafka UI**: Kafka可视化管理界面

### 生产环境 (prod)
- **MySQL 8.0**: 1主3从复制架构，提供高可用性和读写分离
- **Redis 7.2**: 1主2从+3哨兵架构，提供高可用性
- **Kafka 7.9.x**: 3节点KRaft集群，提供高可用性和容错能力
- **Kafka UI**: Kafka集群可视化管理界面

## 环境要求

- Docker 20.0+
- Docker Compose 1.29+

## 使用说明

统一使用[docker-manager.sh](file:///Users/hu/MyProject/springboot-docker-app/quick-docker/scripts/docker-manager.sh)脚本管理所有环境：

```bash
# 启动开发环境
./scripts/docker-manager.sh start dev

# 启动生产环境
./scripts/docker-manager.sh start prod

# 停止开发环境
./scripts/docker-manager.sh stop dev

# 重启生产环境
./scripts/docker-manager.sh restart prod

# 查看环境状态
./scripts/docker-manager.sh status dev
./scripts/docker-manager.sh status prod

# 查看日志
./scripts/docker-manager.sh logs dev
./scripts/docker-manager.sh logs prod mysql

# 备份数据
./scripts/docker-manager.sh backup dev
./scripts/docker-manager.sh backup prod

# 恢复备份
./scripts/docker-manager.sh restore prod backup_name

# 清理环境
./scripts/docker-manager.sh clean dev
./scripts/docker-manager.sh clean prod
./scripts/docker-manager.sh clean all

# 执行健康检查
./scripts/docker-manager.sh health dev
./scripts/docker-manager.sh health prod

# 进入容器shell环境
./scripts/docker-manager.sh shell dev mysql
./scripts/docker-manager.sh shell prod redis-master

# 查看资源使用情况
./scripts/docker-manager.sh stats dev

# 在容器中执行命令
./scripts/docker-manager.sh exec dev mysql 'mysql -u root -p'

# 扩缩容服务
./scripts/docker-manager.sh scale dev redis=3

# 验证配置
./scripts/docker-manager.sh validate dev

# 查看帮助
./scripts/docker-manager.sh --help
```

## 环境访问端口

### 开发环境端口
| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL | 3306 | 数据库服务 |
| Redis | 6379 | 缓存服务 |
| Kafka | 9092 | 消息队列服务 |
| Kafka UI | 8090 | Kafka管理界面 |

### 生产环境端口
| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL Master | 3306 | 主数据库 |
| MySQL Slave 1 | 3307 | 从数据库1 |
| MySQL Slave 2 | 3308 | 从数据库2 |
| MySQL Slave 3 | 3309 | 从数据库3 |
| Redis Master | 6379 | 主缓存服务 |
| Redis Slave 1 | 6380 | 从缓存服务1 |
| Redis Slave 2 | 6381 | 从缓存服务2 |
| Redis Sentinel 1 | 26379 | 哨兵服务1 |
| Redis Sentinel 2 | 26380 | 哨兵服务2 |
| Redis Sentinel 3 | 26381 | 哨兵服务3 |
| Kafka Node 1 | 9092 | Kafka节点1 |
| Kafka Node 2 | 9093 | Kafka节点2 |
| Kafka Node 3 | 9094 | Kafka节点3 |
| Kafka UI | 8091 | Kafka管理界面 |

## Kafka UI 访问

启动环境后，可以通过以下地址访问Kafka UI：

- 开发环境: http://localhost:8090
- 生产环境: http://localhost:8091

在Kafka UI中可以方便地管理Kafka集群、主题、消费者组等。

## 容器Shell访问

新增的shell命令可以方便地进入任何容器的shell环境，便于调试和排查问题：

```bash
# 进入开发环境的MySQL容器
./scripts/docker-manager.sh shell dev mysql

# 进入生产环境的Redis主节点容器
./scripts/docker-manager.sh shell prod redis-master

# 进入开发环境的Kafka容器
./scripts/docker-manager.sh shell dev kafka

# 进入生产环境的第一个Kafka节点容器
./scripts/docker-manager.sh shell prod kafka-1
```

## 健康检查

项目提供了健康检查功能：

```bash
# 使用管理脚本进行环境特定的健康检查
./scripts/docker-manager.sh health dev
./scripts/docker-manager.sh health prod

# 使用独立的健康检查脚本
./scripts/health-check.sh          # 检查所有环境
./scripts/health-check.sh -e dev   # 检查开发环境
./scripts/health-check.sh -e prod  # 检查生产环境
./scripts/health-check.sh --help   # 查看帮助信息
```

## 数据持久化

所有环境的数据都通过Docker卷进行持久化存储：

- 开发环境数据存储在 `data/dev/` 目录下
- 生产环境数据存储在 `data/prod/` 目录下

## 备份与恢复

支持完整的数据备份与恢复功能：

```bash
# 备份环境数据
./scripts/docker-manager.sh backup dev
./scripts/docker-manager.sh backup prod

# 查看备份列表
./scripts/docker-manager.sh list-backups dev
./scripts/docker-manager.sh list-backups prod

# 恢复备份数据
./scripts/docker-manager.sh restore dev backup_name
./scripts/docker-manager.sh restore prod backup_name
```

## 脚本详细说明

### docker-manager.sh 脚本

这是项目的统一管理脚本，提供了完整的环境生命周期管理功能：

**主要功能：**
- 环境启动/停止/重启
- 容器状态查看
- 日志查看和跟踪
- 数据备份与恢复
- 环境清理
- 健康检查
- 容器shell访问
- 资源使用情况监控
- 服务扩缩容
- 配置验证

**支持的命令：**
- `start <env> [service]` - 启动指定环境，可选特定服务
- `stop <env> [service]` - 停止指定环境，可选特定服务
- `restart <env> [service]` - 重启指定环境，可选特定服务
- `up <env> [service]` - 创建并启动指定环境，可选特定服务
- `down <env> [service]` - 停止并删除指定环境，可选特定服务
- `rebuild <env> [service]` - 重新构建并启动指定环境，可选特定服务
- `status <env>` - 查看指定环境状态
- `logs <env> [service]` - 查看指定环境日志，可选特定服务
- `ps <env>` - 查看指定环境运行的容器
- `stats <env>` - 查看指定环境资源使用情况
- `backup <env>` - 备份指定环境数据
- `restore <env> <backup_name>` - 恢复指定环境数据
- `clean <env>` - 清理指定环境 (dev|prod|all)
- `list-backups <env>` - 列出指定环境的备份
- `health <env>` - 检查指定环境健康状态
- `exec <env> <service> <cmd>` - 在指定服务容器中执行命令
- `scale <env> <service>=<num>` - 扩缩容指定服务
- `validate <env>` - 验证指定环境配置
- `shell <env> <service>` - 进入指定服务容器的shell环境

### health-check.sh 脚本

这是专门用于健康检查的脚本，可以检查Docker服务和各个组件的运行状态：

**主要功能：**
- 检查Docker服务是否正常运行
- 检查开发环境各组件状态（MySQL、Redis、Kafka、Kafka UI）
- 检查生产环境各组件状态（MySQL主从、Redis主从哨兵、Kafka集群、Kafka UI）
- 支持指定环境检查（dev/prod/all）

**使用方法：**
```bash
# 检查所有环境
./scripts/health-check.sh

# 检查开发环境
./scripts/health-check.sh -e dev

# 检查生产环境
./scripts/health-check.sh -e prod

# 显示帮助信息
./scripts/health-check.sh --help
```

## 安全说明

项目中的敏感信息通过环境变量配置，请勿将.env文件提交到版本控制系统中。

## 架构特点

### 开发环境
- 简化配置，适合开发测试使用
- 单节点部署，资源占用较少
- 快速启动，便于本地开发调试

### 生产环境
- 高可用架构设计
- 主从复制提供数据冗余
- 哨兵机制实现自动故障转移
- 集群部署提供负载均衡和容错能力