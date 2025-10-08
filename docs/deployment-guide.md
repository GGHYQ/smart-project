# 部署指南

## 部署架构

Smart Scaffold 支持两种部署架构：

### 开发环境架构
- 单节点部署
- 资源消耗低
- 快速启动
- 适合开发和测试

### 生产环境架构
- 3节点高可用集群
- 负载均衡
- 数据库主从复制
- Redis哨兵模式
- Kafka集群
- 适合生产环境

## 系统要求

### 最低配置

| 组件 | 开发环境 | 生产环境 |
|------|----------|----------|
| CPU | 2核心 | 8核心 |
| 内存 | 4GB | 16GB |
| 磁盘 | 20GB | 100GB |
| 网络 | 100Mbps | 1Gbps |

### 推荐配置

| 组件 | 开发环境 | 生产环境 |
|------|----------|----------|
| CPU | 4核心 | 16核心 |
| 内存 | 8GB | 32GB |
| 磁盘 | 50GB SSD | 500GB SSD |
| 网络 | 1Gbps | 10Gbps |

### 软件依赖

- Docker 20.10+
- Docker Compose 2.0+
- Linux内核 4.0+
- 文件系统支持: ext4, xfs

## 开发环境部署

### 快速部署

使用一键启动脚本：

```bash
# 克隆项目
git clone https://github.com/enterprise/smart-scaffold.git
cd smart-scaffold

# 一键启动
./scripts/quick-start.sh
```

### 手动部署

```bash
# 1. 启动基础服务
docker-compose up -d mysql redis kafka zookeeper

# 2. 等待服务启动
sleep 30

# 3. 检查服务状态
docker-compose ps

# 4. 启动应用
docker-compose up -d app

# 5. 启动Nginx代理
docker-compose up -d nginx
```

### 验证部署

```bash
# 检查服务状态
./scripts/manage.sh status

# 健康检查
curl http://localhost:8080/api/health/check

# 访问Swagger文档
open http://localhost:8080/swagger-ui.html
```

## 生产环境部署

### 前置准备

#### 1. 服务器准备

准备3台服务器，建议配置：
- CPU: 8核心或以上
- 内存: 16GB或以上
- 磁盘: 100GB SSD或以上
- 网络: 1Gbps或以上

#### 2. 网络配置

确保服务器之间网络互通：
```bash
# 测试网络连通性
ping server1
ping server2
ping server3

# 测试端口连通性
telnet server1 3306
telnet server1 6379
telnet server1 9092
```

#### 3. 安装Docker

在所有服务器上安装Docker：

```bash
# 安装Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# 安装Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/1.29.2/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker
```

### 配置文件准备

#### 1. 复制配置模板

```bash
cp .env.prod.example .env.prod
```

#### 2. 修改生产环境配置

编辑 `.env.prod` 文件：

```bash
# 数据库配置 - 使用强密码
MYSQL_ROOT_PASSWORD=your_very_secure_root_password_here
MYSQL_DATABASE=smart_scaffold_prod
MYSQL_USER=scaffold_prod
MYSQL_PASSWORD=your_very_secure_db_password_here
MYSQL_REPLICATION_PASSWORD=your_very_secure_replication_password_here

# Redis配置 - 使用强密码
REDIS_PASSWORD=your_very_secure_redis_password_here

# JWT密钥 - 256位随机密钥
JWT_SECRET_KEY=your_256_bit_jwt_secret_key_here_make_it_very_long_and_random

# 加密密钥 - 32位随机密钥
ENCRYPTION_KEY=your_32_character_encryption_key_here

# 其他安全配置...
```

#### 3. 生成安全密钥

```bash
# 生成JWT密钥
openssl rand -base64 64

# 生成加密密钥
openssl rand -base64 32

# 生成数据库密码
openssl rand -base64 32
```

### 部署步骤

#### 1. 部署数据库集群

```bash
# 启动MySQL主从复制
./scripts/manage.sh start -e prod

# 验证主从复制
docker exec smart-scaffold-mysql-master mysql -u root -p${MYSQL_ROOT_PASSWORD} -e "SHOW MASTER STATUS\G"
docker exec smart-scaffold-mysql-slave mysql -u root -p${MYSQL_ROOT_PASSWORD} -e "SHOW SLAVE STATUS\G"
```

#### 2. 部署Redis集群

```bash
# 启动Redis哨兵模式
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d redis-master redis-slave redis-sentinel-1 redis-sentinel-2 redis-sentinel-3

# 验证哨兵状态
docker exec smart-scaffold-redis-sentinel-1 redis-cli -p 26379 sentinel masters
```

#### 3. 部署Kafka集群

```bash
# 启动Zookeeper集群
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d zookeeper-1 zookeeper-2 zookeeper-3

# 等待Zookeeper启动
sleep 30

# 启动Kafka集群
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d kafka-1 kafka-2 kafka-3

# 验证Kafka集群
docker exec smart-scaffold-kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --list
```

#### 4. 部署应用集群

```bash
# 构建应用镜像
./scripts/manage.sh build

# 启动应用实例
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d app-1 app-2 app-3

# 启动Nginx负载均衡
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d nginx
```

#### 5. 验证部署

```bash
# 检查所有服务状态
./scripts/manage.sh status -e prod

# 健康检查
./scripts/manage.sh health -e prod

# 负载均衡测试
for i in {1..10}; do
  curl -s http://localhost/api/health/check | jq '.data.timestamp'
done
```

### SSL/TLS配置

#### 1. 生成SSL证书

```bash
# 使用Let's Encrypt生成免费证书
sudo apt-get install certbot
sudo certbot certonly --standalone -d yourdomain.com

# 或使用自签名证书（仅用于测试）
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout docker/prod/nginx/ssl/server.key \
  -out docker/prod/nginx/ssl/server.crt
```

#### 2. 配置Nginx SSL

编辑 `docker/prod/nginx/conf.d/default.conf`：

```nginx
server {
    listen 443 ssl http2;
    server_name yourdomain.com;
    
    ssl_certificate /etc/nginx/ssl/server.crt;
    ssl_certificate_key /etc/nginx/ssl/server.key;
    
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512;
    ssl_prefer_server_ciphers off;
    
    # 其他配置...
}

# HTTP重定向到HTTPS
server {
    listen 80;
    server_name yourdomain.com;
    return 301 https://$server_name$request_uri;
}
```

## 监控和告警

### Prometheus监控

#### 1. 添加Prometheus配置

创建 `docker/prod/prometheus/prometheus.yml`：

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'smart-scaffold'
    static_configs:
      - targets: ['app-1:8080', 'app-2:8080', 'app-3:8080']
    metrics_path: /actuator/prometheus
```

#### 2. 启动Prometheus

```bash
docker run -d \
  --name prometheus \
  --network smart-scaffold-prod-network \
  -p 9090:9090 \
  -v $(pwd)/docker/prod/prometheus/prometheus.yml:/etc/prometheus/prometheus.yml \
  prom/prometheus
```

### Grafana可视化

```bash
# 启动Grafana
docker run -d \
  --name grafana \
  --network smart-scaffold-prod-network \
  -p 3000:3000 \
  -e "GF_SECURITY_ADMIN_PASSWORD=admin123" \
  grafana/grafana

# 访问Grafana
open http://localhost:3000
```

### 日志聚合

使用ELK Stack收集和分析日志：

```bash
# 启动Elasticsearch
docker run -d \
  --name elasticsearch \
  --network smart-scaffold-prod-network \
  -p 9200:9200 \
  -e "discovery.type=single-node" \
  elasticsearch:7.17.0

# 启动Logstash
docker run -d \
  --name logstash \
  --network smart-scaffold-prod-network \
  -p 5044:5044 \
  logstash:7.17.0

# 启动Kibana
docker run -d \
  --name kibana \
  --network smart-scaffold-prod-network \
  -p 5601:5601 \
  kibana:7.17.0
```

## 备份和恢复

### 数据库备份

#### 自动备份脚本

创建 `scripts/backup-mysql.sh`：

```bash
#!/bin/bash

BACKUP_DIR="/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/smart_scaffold_$DATE.sql"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
docker exec smart-scaffold-mysql-master mysqldump \
  -u root -p$MYSQL_ROOT_PASSWORD \
  --all-databases \
  --single-transaction \
  --routines \
  --triggers > $BACKUP_FILE

# 压缩备份文件
gzip $BACKUP_FILE

# 删除7天前的备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete

echo "备份完成: $BACKUP_FILE.gz"
```

#### 设置定时备份

```bash
# 添加到crontab
crontab -e

# 每天凌晨2点执行备份
0 2 * * * /path/to/scripts/backup-mysql.sh
```

### Redis备份

```bash
# 手动备份Redis
docker exec smart-scaffold-redis-master redis-cli BGSAVE

# 复制RDB文件
docker cp smart-scaffold-redis-master:/data/dump.rdb ./backup/redis/
```

### 恢复数据

#### 恢复MySQL

```bash
# 解压备份文件
gunzip backup/mysql/smart_scaffold_20240101_020000.sql.gz

# 恢复数据
docker exec -i smart-scaffold-mysql-master mysql \
  -u root -p$MYSQL_ROOT_PASSWORD < backup/mysql/smart_scaffold_20240101_020000.sql
```

#### 恢复Redis

```bash
# 停止Redis
docker stop smart-scaffold-redis-master

# 复制备份文件
docker cp backup/redis/dump.rdb smart-scaffold-redis-master:/data/

# 启动Redis
docker start smart-scaffold-redis-master
```

## 性能优化

### JVM优化

修改应用启动参数：

```dockerfile
ENV JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError"
```

### 数据库优化

#### MySQL配置优化

编辑 `docker/prod/mysql/master/conf/my.cnf`：

```ini
[mysqld]
# 内存配置
innodb_buffer_pool_size = 8G
innodb_log_file_size = 1G
innodb_log_buffer_size = 64M

# 连接配置
max_connections = 1000
thread_cache_size = 100

# 查询优化
query_cache_type = 1
query_cache_size = 256M
```

### Redis优化

```conf
# 内存优化
maxmemory 4gb
maxmemory-policy allkeys-lru

# 持久化优化
save 900 1
save 300 10
save 60 10000

# 网络优化
tcp-keepalive 300
timeout 300
```

### Kafka优化

```properties
# 内存配置
heap.opts=-Xmx2G -Xms2G

# 网络配置
socket.send.buffer.bytes=102400
socket.receive.buffer.bytes=102400
socket.request.max.bytes=104857600

# 日志配置
log.segment.bytes=1073741824
log.retention.hours=168
```

## 安全加固

### 网络安全

#### 防火墙配置

```bash
# 只允许必要端口
sudo ufw allow 22    # SSH
sudo ufw allow 80    # HTTP
sudo ufw allow 443   # HTTPS
sudo ufw enable
```

#### 内网通信

```bash
# 配置内网访问规则
sudo ufw allow from 10.0.0.0/8 to any port 3306   # MySQL
sudo ufw allow from 10.0.0.0/8 to any port 6379   # Redis
sudo ufw allow from 10.0.0.0/8 to any port 9092   # Kafka
```

### 应用安全

#### 1. 敏感信息加密

```bash
# 使用Docker secrets管理敏感信息
echo "your_secret_password" | docker secret create db_password -
```

#### 2. 定期安全更新

```bash
# 自动更新系统
sudo apt-get update && sudo apt-get upgrade -y

# 更新Docker镜像
docker-compose pull
docker-compose up -d
```

#### 3. 访问控制

配置IP白名单：

```nginx
# 限制管理界面访问
location /actuator/ {
    allow 10.0.0.0/8;
    allow 172.16.0.0/12;
    allow 192.168.0.0/16;
    deny all;
    
    proxy_pass http://backend;
}
```

## 故障处理

### 常见问题排查

#### 1. 服务启动失败

```bash
# 查看容器日志
docker logs smart-scaffold-app-1

# 查看系统资源
docker stats

# 检查端口占用
netstat -tulpn | grep :8080
```

#### 2. 数据库连接失败

```bash
# 检查MySQL状态
docker exec smart-scaffold-mysql-master mysqladmin ping

# 检查网络连接
docker exec smart-scaffold-app-1 ping mysql-master

# 查看错误日志
docker logs smart-scaffold-mysql-master
```

#### 3. Redis连接失败

```bash
# 检查Redis状态
docker exec smart-scaffold-redis-master redis-cli ping

# 检查哨兵状态
docker exec smart-scaffold-redis-sentinel-1 redis-cli -p 26379 sentinel masters
```

### 应急处理流程

#### 1. 服务降级

```bash
# 停止非核心服务
docker stop smart-scaffold-kafka-ui

# 减少应用实例
docker stop smart-scaffold-app-3
```

#### 2. 快速恢复

```bash
# 重启所有服务
./scripts/manage.sh restart -e prod

# 检查服务状态
./scripts/manage.sh health -e prod
```

#### 3. 数据恢复

```bash
# 从备份恢复
./scripts/manage.sh restore backup/latest.tar.gz -e prod
```

## 扩容指南

### 水平扩容

#### 增加应用实例

```bash
# 扩容到5个实例
./scripts/manage.sh scale app 5 -e prod

# 更新Nginx配置
vim docker/prod/nginx/conf.d/default.conf
```

#### 增加数据库只读实例

```bash
# 添加更多MySQL从库
docker-compose -f docker-compose.prod.yml scale mysql-slave=3
```

### 垂直扩容

#### 增加容器资源

编辑 `docker-compose.prod.yml`：

```yaml
services:
  app-1:
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 4G
        reservations:
          cpus: '1.0'
          memory: 2G
```

## 维护指南

### 定期维护任务

#### 1. 日志清理

```bash
# 清理Docker日志
docker system prune -f

# 清理应用日志
find /app/logs -name "*.log" -mtime +30 -delete
```

#### 2. 性能监控

```bash
# 检查系统性能
./scripts/manage.sh stats -e prod

# 检查数据库性能
docker exec smart-scaffold-mysql-master mysql -u root -p -e "SHOW PROCESSLIST;"
```

#### 3. 安全检查

```bash
# 检查容器安全
docker scan smart-scaffold:latest

# 检查系统更新
sudo apt list --upgradable
```

### 版本升级

#### 1. 蓝绿部署

```bash
# 1. 构建新版本
git checkout v2.0.0
./scripts/manage.sh build

# 2. 启动绿色环境
docker-compose -f docker-compose.green.yml up -d

# 3. 切换流量
# 更新Nginx配置指向绿色环境

# 4. 验证新版本
curl http://localhost/api/health/check

# 5. 停止蓝色环境
docker-compose -f docker-compose.prod.yml down
```

#### 2. 滚动更新

```bash
# 逐个更新应用实例
./scripts/manage.sh update app-1 -e prod
./scripts/manage.sh update app-2 -e prod
./scripts/manage.sh update app-3 -e prod
```