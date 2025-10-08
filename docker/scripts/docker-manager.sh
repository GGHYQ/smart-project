#!/bin/bash

# 企业级Docker容器环境统一管理脚本
# 支持dev和prod环境的完整生命周期管理

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# 脚本目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

# 环境配置
DEV_COMPOSE="$PROJECT_DIR/dev/docker-compose.yml"
PROD_COMPOSE="$PROJECT_DIR/prod/docker-compose.yml"
DEV_ENV="$PROJECT_DIR/dev/.env"
PROD_ENV="$PROJECT_DIR/prod/.env"

# 数据目录
DEV_DATA="$PROJECT_DIR/data/dev"
PROD_DATA="$PROJECT_DIR/data/prod"

# 备份目录
BACKUP_DIR="$PROJECT_DIR/backups"

# 日志文件
LOG_FILE="$PROJECT_DIR/logs/docker-manager.log"

# 创建日志目录
mkdir -p "$PROJECT_DIR/logs"

# 日志记录函数
log() {
    echo -e "[$(date '+%Y-%m-%d %H:%M:%S')] $1" | tee -a "$LOG_FILE"
}

# 打印带颜色的信息
print_info() {
    log "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    log "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    log "${RED}[ERROR]${NC} $1"
}

print_success() {
    log "${GREEN}[SUCCESS]${NC} $1"
}

print_debug() {
    if [[ "$VERBOSE" == "1" ]]; then
        log "${CYAN}[DEBUG]${NC} $1"
    fi
}

# 显示帮助信息
show_help() {
    echo "企业级Docker容器环境统一管理工具"
    echo "Usage: $0 [OPTIONS] COMMAND"
    echo ""
    echo "Commands:"
    echo "  start <env> [service]        启动指定环境 (dev|prod)，可选特定服务"
    echo "  stop <env> [service]         停止指定环境 (dev|prod)，可选特定服务"
    echo "  restart <env> [service]      重启指定环境 (dev|prod)，可选特定服务"
    echo "  up <env> [service]           创建并启动指定环境 (dev|prod)，可选特定服务"
    echo "  down <env> [service]         停止并删除指定环境 (dev|prod)，可选特定服务"
    echo "  rebuild <env> [service]      重新构建并启动指定环境 (dev|prod)，可选特定服务"
    echo "  status <env>                 查看指定环境状态 (dev|prod)"
    echo "  logs <env> [service]         查看指定环境日志，可选特定服务"
    echo "  ps <env>                     查看指定环境运行的容器"
    echo "  stats <env>                  查看指定环境资源使用情况"
    echo "  backup <env>                 备份指定环境数据 (dev|prod)"
    echo "  restore <env> <backup_name>  恢复指定环境数据"
    echo "  clean <env>                  清理指定环境 (dev|prod|all)"
    echo "  list-backups <env>           列出指定环境的备份"
    echo "  health <env>                 检查指定环境健康状态"
    echo "  exec <env> <service> <cmd>   在指定服务容器中执行命令"
    echo "  scale <env> <service>=<num>  扩缩容指定服务"
    echo "  validate <env>               验证指定环境配置"
    echo "  shell <env> <service>        进入指定服务容器的shell环境"
    echo ""
    echo "Options:"
    echo "  -h, --help      显示帮助信息"
    echo "  -v, --verbose   显示详细信息"
    echo ""
    echo "Examples:"
    echo "  $0 start dev"
    echo "  $0 start dev mysql"
    echo "  $0 stop prod redis"
    echo "  $0 status prod"
    echo "  $0 logs dev mysql"
    echo "  $0 backup prod"
    echo "  $0 exec dev mysql 'mysql -u root -p'"
    echo "  $0 scale dev redis=3"
    echo "  $0 shell dev mysql"
    echo "  $0 up dev"
    echo "  $0 down dev"
    echo "  $0 rebuild dev"
}

# 检查Docker是否运行
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker未安装或未运行"
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        print_error "Docker daemon未运行"
        exit 1
    fi
}

# 检查Docker Compose是否可用
check_docker_compose() {
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose未安装"
        exit 1
    fi
}

# 验证环境参数
validate_env() {
    local env=$1
    if [[ "$env" != "dev" && "$env" != "prod" ]]; then
        print_error "无效的环境参数: $env (应为 dev 或 prod)"
        exit 1
    fi
}

# 获取Compose文件和环境文件路径
get_compose_files() {
    local env=$1
    if [[ "$env" == "dev" ]]; then
        COMPOSE_FILE="$DEV_COMPOSE"
        ENV_FILE="$DEV_ENV"
        DATA_DIR="$DEV_DATA"
    else
        COMPOSE_FILE="$PROD_COMPOSE"
        ENV_FILE="$PROD_ENV"
        DATA_DIR="$PROD_DATA"
    fi
}

# 创建数据目录
create_data_dirs() {
    local env=$1
    print_info "创建${env}环境数据目录..."
    
    if [[ "$env" == "dev" ]]; then
        mkdir -p "$DEV_DATA/mysql/data"
        mkdir -p "$DEV_DATA/redis/data"
        mkdir -p "$DEV_DATA/kafka/data"
        chmod 755 "$DEV_DATA/mysql/data"
        chmod 755 "$DEV_DATA/redis/data"
        chmod 755 "$DEV_DATA/kafka/data"
    else
        mkdir -p "$PROD_DATA/mysql/master/data"
        mkdir -p "$PROD_DATA/mysql/slave1/data"
        mkdir -p "$PROD_DATA/mysql/slave2/data"
        mkdir -p "$PROD_DATA/mysql/slave3/data"
        mkdir -p "$PROD_DATA/redis/master/data"
        mkdir -p "$PROD_DATA/redis/slave1/data"
        mkdir -p "$PROD_DATA/redis/slave2/data"
        mkdir -p "$PROD_DATA/kafka/node1/data"
        mkdir -p "$PROD_DATA/kafka/node2/data"
        mkdir -p "$PROD_DATA/kafka/node3/data"
        
        chmod 755 "$PROD_DATA/mysql/master/data"
        chmod 755 "$PROD_DATA/mysql/slave1/data"
        chmod 755 "$PROD_DATA/mysql/slave2/data"
        chmod 755 "$PROD_DATA/mysql/slave3/data"
        chmod 755 "$PROD_DATA/redis/master/data"
        chmod 755 "$PROD_DATA/redis/slave1/data"
        chmod 755 "$PROD_DATA/redis/slave2/data"
        chmod 755 "$PROD_DATA/kafka/node1/data"
        chmod 755 "$PROD_DATA/kafka/node2/data"
        chmod 755 "$PROD_DATA/kafka/node3/data"
    fi
    
    print_success "${env}环境数据目录创建完成"
}

# 启动环境或服务
start_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "启动${env}环境..."
    
    # 检查配置文件是否存在
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    # 创建数据目录
    create_data_dirs "$env"
    
    # 启动服务
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" start "$service"
        else
            # 如果环境已经存在但停止了，使用start命令启动
            # 否则使用up命令创建并启动
            if docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" ps | grep -q "Exit"; then
                docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" start
            else
                docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d
            fi
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" start "$service"
        else
            # 如果环境已经存在但停止了，使用start命令启动
            # 否则使用up命令创建并启动
            if docker-compose -f "$COMPOSE_FILE" ps | grep -q "Exit"; then
                docker-compose -f "$COMPOSE_FILE" start
            else
                docker-compose -f "$COMPOSE_FILE" up -d
            fi
        fi
    fi
    
    print_success "${env}环境启动完成"
}

# 停止环境或服务
stop_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "停止${env}环境..."
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "停止${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" stop "$service"
        else
            # 使用stop命令而不是down命令来停止环境
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" stop
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "停止${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" stop "$service"
        else
            # 使用stop命令而不是down命令来停止环境
            docker-compose -f "$COMPOSE_FILE" stop
        fi
    fi
    
    print_success "${env}环境已停止"
}

# 重启环境或服务
restart_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "重启${env}环境..."
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "重启${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" restart "$service"
        else
            # 使用restart命令而不是down+up来重启环境
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" restart
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "重启${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" restart "$service"
        else
            # 使用restart命令而不是down+up来重启环境
            docker-compose -f "$COMPOSE_FILE" restart
        fi
    fi
    
    if [[ -z "$service" ]]; then
        print_success "${env}环境重启完成"
    else
        print_success "${env}环境中的${service}服务重启完成"
    fi
}

# 查看环境状态
status_env() {
    local env=$1
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    print_info "${env}环境状态:"
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" ps
    else
        docker-compose -f "$COMPOSE_FILE" ps
    fi
}

# 查看日志
logs_env() {
    local env=$1
    local service=$2
    local lines=${3:-100}  # 默认显示100行日志
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE "
        exit 1
    fi
    
    if [[ -n "$service" ]]; then
        print_info "查看 ${env} 环境 ${service} 服务日志 (最近 ${lines} 行)..."
        if [[ -f "$ENV_FILE" ]]; then
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" logs --tail="$lines" -f "$service"
        else
            docker-compose -f "$COMPOSE_FILE" logs --tail="$lines" -f "$service"
        fi
    else
        print_info "查看 ${env} 环境所有服务日志 (最近 ${lines} 行)..."
        if [[ -f "$ENV_FILE" ]]; then
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" logs --tail="$lines" -f
        else
            docker-compose -f "$COMPOSE_FILE" logs --tail="$lines" -f
        fi
    fi
}

# 备份环境数据
backup_env() {
    local env=$1
    validate_env "$env"
    get_compose_files "$env"
    
    local timestamp=$(date +"%Y%m%d_%H%M%S")
    local backup_name="${env}_backup_${timestamp}"
    local backup_path="$BACKUP_DIR/$env/$backup_name"
    
    print_info "开始备份${env} 环境数据..."
    
    # 创建备份目录
    mkdir -p "$backup_path"
    
    # 根据环境类型执行不同的备份策略
    if [[ "$env" == "dev" ]]; then
        # 开发环境备份
        if docker ps | grep -q "dev-mysql"; then
            print_info "备份MySQL数据库..."
            docker exec dev-mysql /usr/bin/mysqldump -u root -p${MYSQL_ROOT_PASSWORD:-root123456} --all-databases > "$backup_path/mysql_backup.sql" 2>/dev/null || true
        fi
        
        if docker ps | grep -q "dev-redis"; then
            print_info "备份Redis数据..."
            docker exec dev-redis redis-cli SAVE >/dev/null 2>&1 || true
            if [[ -d "$DEV_DATA/redis/data" ]]; then
                cp -r "$DEV_DATA/redis/data" "$backup_path/redis_data" 2>/dev/null || true
            fi
        fi
    else
        # 生产环境备份
        if docker ps | grep -q "prod-mysql-master"; then
            print_info "备份MySQL主库数据..."
            docker exec prod-mysql-master /usr/bin/mysqldump -u root -p${MYSQL_ROOT_PASSWORD:-MasterRoot123456} --all-databases > "$backup_path/mysql_master_backup.sql" 2>/dev/null || true
        fi
        
        if docker ps | grep -q "prod-redis-master"; then
            print_info "备份Redis主库数据..."
            docker exec prod-redis-master redis-cli SAVE >/dev/null 2>&1 || true
            if [[ -d "$PROD_DATA/redis/master/data" ]]; then
                cp -r "$PROD_DATA/redis/master/data" "$backup_path/redis_master_data" 2>/dev/null || true
            fi
        fi
    fi
    
    print_success "${env} 环境数据备份完成: $backup_path"
}

# 列出备份
list_backups() {
    local env=$1
    validate_env "$env"
    
    local backup_dir="$BACKUP_DIR/$env"
    
    if [[ ! -d "$backup_dir" ]]; then
        print_info "没有找到${env} 环境的备份"
        return
    fi
    
    print_info "${env} 环境备份列表:"
    ls -la "$backup_dir"
}

# 恢复备份
restore_backup() {
    local env=$1
    local backup_name=$2
    validate_env "$env"
    
    if [[ -z "$backup_name" ]]; then
        print_error "请指定要恢复的备份名称"
        exit 1
    fi
    
    local backup_path="$BACKUP_DIR/$env/$backup_name"
    
    if [[ ! -d "$backup_path" ]]; then
        print_error "备份不存在: $backup_path"
        exit 1
    fi
    
    print_warn "警告: 恢复备份将覆盖当前数据，此操作不可逆!"
    read -p "确认恢复备份 $backup_name? (yes/no): " confirm
    
    if [[ "$confirm" != "yes" ]]; then
        print_info "操作已取消"
        return
    fi
    
    print_info "开始恢复${env} 环境备份: $backup_name"
    
    # 停止环境
    stop_env "$env"
    
    # 根据备份内容恢复数据
    if [[ -f "$backup_path/mysql_backup.sql" ]]; then
        print_info "恢复MySQL数据..."
        # 启动环境后再恢复数据
        start_env "$env"
        sleep 10  # 等待数据库启动
        
        if [[ "$env" == "dev" ]]; then
            docker exec -i dev-mysql /usr/bin/mysql -u root -p${MYSQL_ROOT_PASSWORD:-root123456} < "$backup_path/mysql_backup.sql" 2>/dev/null || true
        else
            docker exec -i prod-mysql-master /usr/bin/mysql -u root -p${MYSQL_ROOT_PASSWORD:-MasterRoot123456} < "$backup_path/mysql_master_backup.sql" 2>/dev/null || true
        fi
    fi
    
    if [[ -d "$backup_path/redis_data" ]]; then
        print_info "恢复Redis数据..."
        if [[ "$env" == "dev" ]]; then
            rm -rf "$DEV_DATA/redis/data"
            cp -r "$backup_path/redis_data" "$DEV_DATA/redis/data"
        else
            rm -rf "$PROD_DATA/redis/master/data"
            cp -r "$backup_path/redis_data" "$PROD_DATA/redis/master/data"
        fi
    fi
    
    print_success "${env} 环境备份恢复完成"
}

# 清理环境
clean_env() {
    local env=$1
    
    if [[ "$env" == "all" ]]; then
        print_warn "警告: 将清理所有环境数据，包括数据卷!"
        read -p "确认清理所有环境? (yes/no): " confirm
        
        if [[ "$confirm" == "yes" ]]; then
            print_info "清理所有环境..."
            if [[ -f "$DEV_COMPOSE" ]]; then
                docker-compose -f "$DEV_COMPOSE" down -v 2>/dev/null || true
            fi
            if [[ -f "$PROD_COMPOSE" ]]; then
                docker-compose -f "$PROD_COMPOSE" down -v 2>/dev/null || true
            fi
            rm -rf "$PROJECT_DIR/data"
            rm -rf "$BACKUP_DIR"
            print_success "所有环境清理完成"
        else
            print_info "操作已取消"
        fi
    elif [[ "$env" == "dev" || "$env" == "prod" ]]; then
        validate_env "$env"
        get_compose_files "$env"
        
        print_warn "警告: 将清理${env} 环境数据，包括数据卷!"
        read -p "确认清理${env} 环境? (yes/no): " confirm
        
        if [[ "$confirm" == "yes" ]]; then
            print_info "清理${env} 环境..."
            if [[ -f "$COMPOSE_FILE" ]]; then
                if [[ -f "$ENV_FILE" ]]; then
                    docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" down -v 2>/dev/null || true
                else
                    docker-compose -f "$COMPOSE_FILE" down -v 2>/dev/null || true
                fi
            fi
            
            if [[ "$env" == "dev" ]]; then
                rm -rf "$DEV_DATA"
            else
                rm -rf "$PROD_DATA"
            fi
            
            print_success "${env} 环境清理完成"
        else
            print_info "操作已取消"
        fi
    else
        print_error "无效的清理参数: $env (应为 dev, prod 或 all)"
        exit 1
    fi
}

# 检查环境健康状态
health_check() {
    local env=$1
    validate_env "$env"
    
    print_info "检查${env}环境健康状态..."
    
    # 调用独立的健康检查脚本
    if [[ "$env" == "dev" ]]; then
        "$SCRIPT_DIR/health-check.sh" -e dev
    else
        "$SCRIPT_DIR/health-check.sh" -e prod
    fi
    
    print_success "${env}环境健康检查完成"
}

# 查看运行的容器
ps_env() {
    local env=$1
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    print_info "${env}环境运行的容器:"
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" ps
    else
        docker-compose -f "$COMPOSE_FILE" ps
    fi
}

# 查看资源使用情况
stats_env() {
    local env=$1
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    print_info "${env}环境资源使用情况:"
    
    # 获取容器列表
    local containers
    if [[ -f "$ENV_FILE" ]]; then
        containers=$(docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" ps -q)
    else
        containers=$(docker-compose -f "$COMPOSE_FILE" ps -q)
    fi
    
    if [[ -z "$containers" ]]; then
        print_info "没有运行中的容器"
        return
    fi
    
    # 显示每个容器的资源使用情况
    echo "CONTAINER ID    NAME                CPU %    MEM USAGE / LIMIT    MEM %    NET I/O         BLOCK I/O"
    for container in $containers; do
        docker stats --no-stream "$container" 2>/dev/null | tail -n +2 || true
    done
}

# 在容器中执行命令
exec_env() {
    local env=$1
    local service=$2
    local cmd=$3
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -z "$service" ]]; then
        print_error "请指定要执行命令的服务"
        exit 1
    fi
    
    print_info "在${env}环境的${service}服务中执行命令: $cmd"
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" exec "$service" $cmd
    else
        docker-compose -f "$COMPOSE_FILE" exec "$service" $cmd
    fi
}

# 扩缩容服务
scale_env() {
    local env=$1
    local scale_param=$2
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -z "$scale_param" ]]; then
        print_error "请指定扩缩容参数，格式: service=num"
        exit 1
    fi
    
    print_info "调整${env}环境服务规模: $scale_param"
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" scale "$scale_param"
    else
        docker-compose -f "$COMPOSE_FILE" scale "$scale_param"
    fi
    
    print_success "服务规模调整完成"
}

# 验证环境配置
validate_env_config() {
    local env=$1
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    print_info "验证${env}环境配置..."
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" config
    else
        docker-compose -f "$COMPOSE_FILE" config
    fi
    
    print_success "${env}环境配置验证完成"
}

# 进入容器shell环境
shell_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -z "$service" ]]; then
        print_error "请指定要进入的容器服务"
        exit 1
    fi
    
    print_info "进入${env}环境的${service}服务容器shell..."
    
    if [[ -f "$ENV_FILE" ]]; then
        docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" exec "$service" sh
    else
        docker-compose -f "$COMPOSE_FILE" exec "$service" sh
    fi
}

# 重新构建并启动环境或服务
rebuild_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "重新构建并启动${env}环境..."
    
    # 检查配置文件是否存在
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    # 创建数据目录
    create_data_dirs "$env"
    
    # 重新构建并启动服务
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "重新构建并启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d --build "$service"
        else
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d --build
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "重新构建并启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" up -d --build "$service"
        else
            docker-compose -f "$COMPOSE_FILE" up -d --build
        fi
    fi
    
    print_success "${env}环境重新构建并启动完成"
}

# 创建并启动环境或服务
up_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "创建并启动${env}环境..."
    
    # 检查配置文件是否存在
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    # 创建数据目录
    create_data_dirs "$env"
    
    # 创建并启动服务
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "创建并启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d "$service"
        else
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "创建并启动${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" up -d "$service"
        else
            docker-compose -f "$COMPOSE_FILE" up -d
        fi
    fi
    
    print_success "${env}环境创建并启动完成"
}

# 停止并删除环境或服务
down_env() {
    local env=$1
    local service=$2
    validate_env "$env"
    get_compose_files "$env"
    
    print_info "停止并删除${env}环境..."
    
    if [[ ! -f "$COMPOSE_FILE" ]]; then
        print_error "Compose文件不存在: $COMPOSE_FILE"
        exit 1
    fi
    
    if [[ -f "$ENV_FILE" ]]; then
        if [[ -n "$service" ]]; then
            print_info "停止并删除${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" stop "$service"
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" rm -f "$service"
        else
            docker-compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" down
        fi
    else
        if [[ -n "$service" ]]; then
            print_info "停止并删除${env}环境中的${service}服务..."
            docker-compose -f "$COMPOSE_FILE" stop "$service"
            docker-compose -f "$COMPOSE_FILE" rm -f "$service"
        else
            docker-compose -f "$COMPOSE_FILE" down
        fi
    fi
    
    print_success "${env}环境已停止并删除"
}

# 主函数
main() {
    # 检查参数
    if [[ $# -eq 0 ]]; then
        show_help
        exit 0
    fi
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            -v|--verbose)
                VERBOSE=1
                shift
                ;;
            start)
                check_docker
                check_docker_compose
                start_env "$2" "$3"
                if [[ -n "$3" ]]; then
                    shift 3
                else
                    shift 2
                fi
                ;;
            stop)
                check_docker
                check_docker_compose
                stop_env "$2" "$3"
                if [[ -n "$3" ]]; then
                    shift 3
                else
                    shift 2
                fi
                ;;
            restart)
                check_docker
                check_docker_compose
                restart_env "$2" "$3"
                if [[ -n "$3" ]]; then
                    shift 3
                else
                    shift 2
                fi
                ;;
            up)
                check_docker
                check_docker_compose
                up_env "$2" "$3"
                shift 3
                ;;
            down)
                check_docker
                check_docker_compose
                down_env "$2" "$3"
                shift 3
                ;;
            rebuild)
                check_docker
                check_docker_compose
                rebuild_env "$2" "$3"
                shift 3
                ;;
            status)
                check_docker
                check_docker_compose
                status_env "$2"
                shift 2
                ;;
            logs)
                check_docker
                check_docker_compose
                logs_env "$2" "$3"
                shift 3
                ;;
            backup)
                check_docker
                backup_env "$2"
                shift 2
                ;;
            restore)
                check_docker
                restore_backup "$2" "$3"
                shift 3
                ;;
            clean)
                check_docker
                clean_env "$2"
                shift 2
                ;;
            list-backups)
                list_backups "$2"
                shift 2
                ;;
            health)
                check_docker
                check_docker_compose
                health_check "$2"
                shift 2
                ;;
            ps)
                check_docker
                check_docker_compose
                ps_env "$2"
                shift 2
                ;;
            stats)
                check_docker
                stats_env "$2"
                shift 2
                ;;
            exec)
                check_docker
                check_docker_compose
                exec_env "$2" "$3" "$4"
                shift 4
                ;;
            scale)
                check_docker
                check_docker_compose
                scale_env "$2" "$3"
                shift 3
                ;;
            validate)
                check_docker
                check_docker_compose
                validate_env_config "$2"
                shift 2
                ;;
            shell)
                check_docker
                check_docker_compose
                shell_env "$2" "$3"
                shift 3
                ;;
            *)
                print_error "未知参数: $1"
                show_help
                exit 1
                ;;
        esac
    done
}

# 执行主函数
main "$@"