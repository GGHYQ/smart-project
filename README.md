# 🚀 Smart Scaffold - 企业级SpringBoot3.x脚手架

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-blue.svg)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-20.10+-blue.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)

> 功能完整、安全可靠、开箱即用的企业级 SpringBoot 3.x 脚手架，支持双环境架构，提供完整的微服务解决方案。

## ✨ 核心特性

### 🎯 双环境架构
- **开发环境 (dev)**: 单节点快速开发，资源消耗低
- **生产环境 (prod)**: 3节点高可用集群，企业级部署

### 🏗️ 完整技术栈
- **应用框架**: SpringBoot 3.x + SaToken + JWT + Maven
- **数据库**: MySQL 8.0 (生产环境主从复制)
- **缓存**: Redis 7.2 (生产环境哨兵模式) + Lettuce6.x + Redisson3.x
- **消息队列**: Kafka 3.x (生产环境3节点集群)
- **协调服务**: Zookeeper (生产环境集群模式)
- **容器化**: Docker + Docker Compose
- **接口文档**: SpringDoc (Swagger3)
- **监控**: Micrometer + Actuator

### 🛡️ 企业级安全
- 强密码策略和密钥管理
- 网络隔离和访问控制
- 数据加密和备份策略
- 完整的审计日志
- JWT令牌认证

### 🔧 智能管理
- Docker容器独立管理
- 一键快速启动脚本
- 自动化部署脚本
- 环境健康监控
- 详细日志管理

## 📁 项目目录结构

```
smart-project/
├── 📄 project-config.properties          # 项目配置文件（可动态修改项目名称）
├── 📄 pom.xml                            # Maven配置文件
├── 📄 Dockerfile                         # Docker镜像构建文件
├── 📂 docker/
│   ├── 📂 dev/                           # 开发环境Docker配置
│   │   ├── 📄 docker-compose.yml         # 开发环境编排文件
│   │   ├── 📂 mysql/
│   │   │   ├── 📂 conf/                  # MySQL配置
│   │   │   └── 📂 init-sql/              # 初始化SQL脚本
│   │   ├── 📂 redis/                     # Redis配置
│   │   └── 📂 nginx/                     # Nginx配置
│   └── 📂 prod/                          # 生产环境Docker配置
│       ├── 📄 docker-compose.yml         # 生产环境编排文件
│       ├── 📂 mysql/
│       │   ├── 📂 master/conf/           # MySQL主库配置
│       │   ├── 📂 slave/conf/            # MySQL从库配置
│       │   └── 📂 init-sql/              # 初始化SQL脚本
│       ├── 📂 redis/                     # Redis哨兵配置
│       └── 📂 nginx/                     # Nginx负载均衡配置
├── 📂 scripts/                           # 管理脚本
│   ├── 📄 quick-start.sh                # 一键启动脚本
│   ├── 📄 manage.sh                     # 项目管理脚本
│   └── 📄 docker-manager.sh             # Docker容器管理
├── 📂 docs/                              # 项目文档
└── 📂 logs/                              # 日志文件
```

## 🚀 快速开始

### 方式一：一键启动（推荐）

```bash
# 克隆项目
git clone https://github.com/enterprise/smart-scaffold.git
cd smart-scaffold

# 一键初始化并启动所有容器
./scripts/quick-start.sh

# 显示帮助信息
./scripts/quick-start.sh --help
```

### 方式二：手动启动

#### 1. 环境要求

- ☕ Java 17+
- 🔧 Maven 3.8+
- 🐳 Docker 20.10+
- 🐙 Docker Compose 2.0+

#### 2. 启动开发环境

```bash
# 启动开发环境（单节点）
./scripts/manage.sh start

# 或进入目录启动
cd docker/dev && docker-compose up -d
```

#### 3. 启动生产环境

```bash
# 复制生产环境配置
cp docker/prod/.env.prod.example docker/prod/.env.prod
# 编辑配置文件，修改密码等敏感信息
vim docker/prod/.env.prod

# 启动生产环境（3节点高可用）
./scripts/manage.sh start -e prod

# 或进入目录启动
cd docker/prod && docker-compose --env-file .env.prod up -d
```

## 🌐 访问地址

### 开发环境

| 服务 | 地址 | 说明 |
|------|------|------|
| 🌍 应用服务 | http://localhost:8080/api | 主要API接口 |
| 📚 API文档 | http://localhost:8080/swagger-ui.html | Swagger接口文档 |
| 💓 健康检查 | http://localhost:8080/api/health/check | 服务健康状态 |
| 📊 监控指标 | http://localhost:8080/api/monitor/metrics | 系统监控指标 |
| 🗃️ Druid监控 | http://localhost:8080/druid | 数据库连接池监控 |
| 🚀 Nginx代理 | http://localhost | 反向代理 |
| 📨 Kafka UI | http://localhost:8090 | Kafka管理界面 |

### 生产环境

| 服务 | 地址 | 说明 |
|------|------|------|
| ⚖️ 负载均衡 | http://localhost | Nginx负载均衡 |
| 🎯 应用实例1 | http://localhost:8081/api | 应用实例1 |
| 🎯 应用实例2 | http://localhost:8082/api | 应用实例2 |
| 🎯 应用实例3 | http://localhost:8083/api | 应用实例3 |

### 数据库连接

| 服务 | 开发环境 | 生产环境 |
|------|----------|----------|
| 🗄️ MySQL | localhost:3306 | 主库:3306, 从库:3307 |
| 🔴 Redis | localhost:6379 | 主:6379, 从:6380, 哨兵:26379-26381 |
| 📬 Kafka | localhost:9092 | 集群:9092,9093,9094 |
| 🐘 Zookeeper | localhost:2181 | 集群:2181,2182,2183 |

### 默认账户

- **用户名**: admin
- **密码**: admin123

## 🔧 管理命令

### 项目管理

```bash
# 查看帮助
./scripts/manage.sh --help

# 启动服务
./scripts/manage.sh start [-e dev|prod]

# 停止服务
./scripts/manage.sh stop [-e dev|prod]

# 重启服务
./scripts/manage.sh restart [-e dev|prod]

# 快速重建应用服务（只重建应用，不重建数据库等其他服务）
./scripts/manage.sh rebuild_app [-e dev|prod]

# 查看状态
./scripts/manage.sh status [-e dev|prod]

# 查看日志
./scripts/manage.sh logs [-s service_name] [-f]

# 在容器中执行命令
./scripts/manage.sh exec service_name "command"

# 健康检查
./scripts/manage.sh health [-e dev|prod]
```

### Docker容器管理

```bash
# 查看帮助
./scripts/docker-manager.sh --help

# 启动服务
./scripts/docker-manager.sh start dev [service_name]

# 停止服务
./scripts/docker-manager.sh stop dev [service_name]

# 重启服务
./scripts/docker-manager.sh restart dev [service_name]

# 创建并启动服务（如果容器不存在则创建）
./scripts/docker-manager.sh up dev [service_name]

# 重新构建并启动服务
./scripts/docker-manager.sh rebuild dev [service_name]

# 停止并删除服务
./scripts/docker-manager.sh down dev [service_name]

# 查看服务状态
./scripts/docker-manager.sh status dev

# 查看服务日志
./scripts/docker-manager.sh logs dev [service_name] [-f]

# 查看运行的容器
./scripts/docker-manager.sh ps dev

# 查看资源使用情况
./scripts/docker-manager.sh stats dev

# 在容器中执行命令
./scripts/docker-manager.sh exec dev service_name command

# 进入容器shell
./scripts/docker-manager.sh shell dev service_name

# 扩缩容服务（仅生产环境）
./scripts/docker-manager.sh scale prod service_name=5

# 备份环境数据
./scripts/docker-manager.sh backup dev

# 恢复环境数据
./scripts/docker-manager.sh restore dev backup_name

# 验证环境配置
./scripts/docker-manager.sh validate dev
```
