#!/bin/bash

# 健康检查脚本
# 检查所有服务是否正常运行

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

# 显示帮助信息
show_help() {
    echo "健康检查脚本"
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Options:"
    echo "  -h, --help      显示帮助信息"
    echo "  -e, --env ENV   指定环境 (dev|prod|all)，默认为all"
    echo ""
    echo "Examples:"
    echo "  $0              # 检查所有环境"
    echo "  $0 -e dev       # 检查开发环境"
    echo "  $0 -e prod      # 检查生产环境"
    echo "  $0 -e all       # 检查所有环境"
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
    
    print_success "Docker运行正常"
}

# 检查开发环境服务
check_dev_services() {
    print_info "检查开发环境服务..."
    
    # 检查MySQL
    if docker ps | grep -q "dev-mysql"; then
        if docker exec dev-mysql mysqladmin ping -h localhost > /dev/null 2>&1; then
            print_success "MySQL服务运行正常"
        else
            print_error "MySQL服务异常"
        fi
    else
        print_warn "MySQL容器未运行"
    fi
    
    # 检查Redis
    if docker ps | grep -q "dev-redis"; then
        if docker exec dev-redis redis-cli ping > /dev/null 2>&1; then
            print_success "Redis服务运行正常"
        else
            print_error "Redis服务异常"
        fi
    else
        print_warn "Redis容器未运行"
    fi
    
    # 检查Kafka
    if docker ps | grep -q "dev-kafka"; then
        if docker exec dev-kafka kafka-broker-api-versions --bootstrap-server localhost:9092 > /dev/null 2>&1; then
            print_success "Kafka服务运行正常"
        else
            print_error "Kafka服务异常"
        fi
    else
        print_warn "Kafka容器未运行"
    fi
    
    # 检查Kafka UI
    if docker ps | grep -q "dev-kafka-ui"; then
        print_success "Kafka UI服务运行正常"
    else
        print_warn "Kafka UI容器未运行"
    fi
}

# 检查生产环境服务
check_prod_services() {
    print_info "检查生产环境服务..."
    
    # 检查MySQL主库
    if docker ps | grep -q "prod-mysql-master"; then
        if docker exec prod-mysql-master mysqladmin ping -h localhost > /dev/null 2>&1; then
            print_success "MySQL主库服务运行正常"
        else
            print_error "MySQL主库服务异常"
        fi
    else
        print_warn "MySQL主库容器未运行"
    fi
    
    # 检查MySQL从库
    mysql_slaves=("prod-mysql-slave-1" "prod-mysql-slave-2" "prod-mysql-slave-3")
    for slave in "${mysql_slaves[@]}"; do
        if docker ps | grep -q "$slave"; then
            if docker exec $slave mysqladmin ping -h localhost > /dev/null 2>&1; then
                print_success "MySQL从库 $slave 服务运行正常"
            else
                print_error "MySQL从库 $slave 服务异常"
            fi
        else
            print_warn "MySQL从库容器 $slave 未运行"
        fi
    done
    
    # 检查Redis主库
    if docker ps | grep -q "prod-redis-master"; then
        if docker exec prod-redis-master redis-cli ping > /dev/null 2>&1; then
            print_success "Redis主库服务运行正常"
        else
            print_error "Redis主库服务异常"
        fi
    else
        print_warn "Redis主库容器未运行"
    fi
    
    # 检查Redis从库
    redis_slaves=("prod-redis-slave-1" "prod-redis-slave-2")
    for slave in "${redis_slaves[@]}"; do
        if docker ps | grep -q "$slave"; then
            if docker exec $slave redis-cli ping > /dev/null 2>&1; then
                print_success "Redis从库 $slave 服务运行正常"
            else
                print_error "Redis从库 $slave 服务异常"
            fi
        else
            print_warn "Redis从库容器 $slave 未运行"
        fi
    done
    
    # 检查Redis哨兵
    redis_sentinels=("prod-redis-sentinel-1" "prod-redis-sentinel-2" "prod-redis-sentinel-3")
    for sentinel in "${redis_sentinels[@]}"; do
        if docker ps | grep -q "$sentinel"; then
            if docker exec $sentinel redis-cli -p 26379 ping > /dev/null 2>&1; then
                print_success "Redis哨兵 $sentinel 服务运行正常"
            else
                print_error "Redis哨兵 $sentinel 服务异常"
            fi
        else
            print_warn "Redis哨兵容器 $sentinel 未运行"
        fi
    done
    
    # 检查Kafka集群
    kafka_nodes=("prod-kafka-1" "prod-kafka-2" "prod-kafka-3")
    for node in "${kafka_nodes[@]}"; do
        if docker ps | grep -q "$node"; then
            if docker exec $node kafka-broker-api-versions --bootstrap-server localhost:9092 > /dev/null 2>&1; then
                print_success "Kafka节点 $node 服务运行正常"
            else
                print_error "Kafka节点 $node 服务异常"
            fi
        else
            print_warn "Kafka节点容器 $node 未运行"
        fi
    done
    
    # 检查Kafka UI
    if docker ps | grep -q "prod-kafka-ui"; then
        print_success "Kafka UI服务运行正常"
    else
        print_warn "Kafka UI容器未运行"
    fi
}

# 主函数
main() {
    local env="all"
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            -e|--env)
                env="$2"
                shift 2
                ;;
            *)
                print_error "未知参数: $1"
                show_help
                exit 1
                ;;
        esac
    done
    
    print_info "开始健康检查..."
    
    # 检查Docker
    check_docker
    
    # 根据指定环境检查服务
    case "$env" in
        dev)
            check_dev_services
            ;;
        prod)
            check_prod_services
            ;;
        all)
            check_dev_services
            check_prod_services
            ;;
        *)
            print_error "无效的环境参数: $env (应为 dev, prod 或 all)"
            exit 1
            ;;
    esac
    
    print_success "健康检查完成"
}

# 执行主函数
main "$@"