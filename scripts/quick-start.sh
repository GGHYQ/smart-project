#!/bin/bash

# =============================================================================
# 快速启动脚本
# 功能：一键初始化并启动所有容器
# 作者：架构师团队
# 版本：1.0.0
# =============================================================================

set -e

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 项目信息
PROJECT_NAME="Smart Scaffold"
VERSION="1.0.0"

# Docker脚本路径
DOCKER_SCRIPTS_DIR="../docker/scripts"


# 显示Logo
show_logo() {
    cat << 'EOF'
   ____                      _     ____            __  __       _     _ 
  / ___| _ __ ___   __ _ _ __| |_  / ___|  ___ __ _|  \/  | ___ | | __| |
  \___ \| '_ ` _ \ / _` | '__| __| \___ \ / __/ _` | |\/| |/ _ \| |/ _` |
   ___) | | | | | | (_| | |  | |_   ___) | (_| (_| | |  | | (_) | | (_| |
  |____/|_| |_| |_|\__,_|_|   \__| |____/ \___\__,_|_|  |_|\___/|_|\__,_|
                                                                         
EOF
}

# 显示帮助信息
show_help() {
    cat << EOF
=============================================================================
$PROJECT_NAME 快速启动脚本 v$VERSION
=============================================================================

用法: $0 [选项]

选项:
  -h, --help      显示帮助信息
  --init          初始化并启动所有容器（默认行为）

示例:
  $0              # 初始化并启动所有容器
  $0 --init       # 初始化并启动所有容器

EOF
}

# 日志函数
log() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] $1${NC}"
}

warn() {
    echo -e "${YELLOW}[$(date +'%Y-%m-%d %H:%M:%S')] WARNING: $1${NC}"
}

info() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')] INFO: $1${NC}"
}

# 解析命令行参数
parse_args() {
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            --init)
                # 默认行为就是init，所以不需要特殊处理
                shift
                ;;
            *)
                warn "未知参数: $1"
                show_help
                exit 1
                ;;
        esac
    done
}

# 显示环境选择菜单
show_environment_menu() {
    echo
    echo "请选择要启动的环境:"
    echo "1) 开发环境 (dev) - 单节点，快速开发"
    echo "2) 生产环境 (prod) - 3节点高可用集群"
    echo "3) 退出"
    echo
    read -p "请输入选择 (1-3): " choice
    
    case $choice in
        1)
            ENVIRONMENT="dev"
            ;;
        2)
            ENVIRONMENT="prod"
            ;;
        3)
            info "退出启动"
            exit 0
            ;;
        *)
            warn "无效选择，请重新输入"
            show_environment_menu
            ;;
    esac
}

# 检查依赖
check_dependencies() {
    info "检查系统依赖..."
    
    # 检查Docker
    if ! command -v docker &> /dev/null; then
        warn "Docker未安装，正在尝试安装..."
        if [[ "$OSTYPE" == "darwin"* ]]; then
            echo "请手动下载安装Docker Desktop: https://www.docker.com/products/docker-desktop"
            exit 1
        elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
            curl -fsSL https://get.docker.com -o get-docker.sh
            sudo sh get-docker.sh
            rm get-docker.sh
        fi
    fi
    
    # 检查Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        warn "Docker Compose未安装，正在尝试安装..."
        sudo curl -L "https://github.com/docker/compose/releases/download/1.29.2/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
        sudo chmod +x /usr/local/bin/docker-compose
    fi
    
    # 检查Java
    if ! command -v java &> /dev/null; then
        warn "Java未安装，请安装Java 17或更高版本"
    fi
    
    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        warn "Maven未安装，请安装Maven 3.8或更高版本"
    fi
    
    log "依赖检查完成"
}

# 检查端口占用
check_port_occupancy() {
    local env="$1"
    info "检查端口占用情况 ($env 环境)..."
    
    local occupied_ports=()
    
    if [ "$env" = "dev" ]; then
        # 开发环境端口检查
        local dev_ports=(8080 3306 6379 9092 2181 8090)
        local port_names=("应用服务(8080)" "MySQL(3306)" "Redis(6379)" "Kafka(9092)"  "Kafka UI(8090)")
        
        for i in "${!dev_ports[@]}"; do
            local port=${dev_ports[$i]}
            local name=${port_names[$i]}
            
            # 检查端口是否被占用
            if lsof -i :$port &> /dev/null; then
                # 检查是否是Docker容器占用的端口
                if ! docker ps --format "table {{.Ports}}" | grep -q ":$port->"; then
                    occupied_ports+=("$name")
                    warn "端口 $name 被其他进程占用"
                else
                    info "端口 $name 已被Docker容器占用（正常）"
                fi
            else
                info "端口 $name 未被占用"
            fi
        done
    else
        # 生产环境端口检查
        local prod_ports=(8081 8082 8083 3306 3307 6379 6380 26379 26380 26381 9092 9093 9094 2181 2182 2183)
        local port_names=("应用实例1(8081)" "应用实例2(8082)" "应用实例3(8083)" "MySQL主库(3306)" "MySQL从库(3307)" "Redis主节点(6379)" "Redis从节点(6380)" "Redis哨兵1(26379)" "Redis哨兵2(26380)" "Redis哨兵3(26381)" "Kafka节点1(9092)" "Kafka节点2(9093)" "Kafka节点3(9094)" "Zookeeper节点1(2181)" "Zookeeper节点2(2182)" "Zookeeper节点3(2183)")
        
        for i in "${!prod_ports[@]}"; do
            local port=${prod_ports[$i]}
            local name=${port_names[$i]}
            
            # 检查端口是否被占用
            if lsof -i :$port &> /dev/null; then
                # 检查是否是Docker容器占用的端口
                if ! docker ps --format "table {{.Ports}}" | grep -q ":$port->"; then
                    occupied_ports+=("$name")
                    warn "端口 $name 被其他进程占用"
                else
                    info "端口 $name 已被Docker容器占用（正常）"
                fi
            else
                info "端口 $name 未被占用"
            fi
        done
    fi
    
    # 如果有端口被非Docker进程占用，询问用户是否继续
    if [ ${#occupied_ports[@]} -ne 0 ]; then
        warn "以下端口被非Docker进程占用: ${occupied_ports[*]}"
        read -p "是否继续启动? (y/N): " continue_anyway
        if [[ ! "$continue_anyway" =~ ^([yY][eE][sS]|[yY])$ ]]; then
            info "退出启动"
            exit 0
        fi
    fi
    
    log "端口检查完成"
}

# 初始化并启动开发环境
init_dev_environment() {
    log "初始化并启动开发环境..."
    
    # 使用docker-manager.sh创建并启动所有服务
    $DOCKER_SCRIPTS_DIR/docker-manager.sh up dev
    
    # 等待服务启动
    info "等待服务启动..."
    sleep 10
    
    # 健康检查
    check_services_health "dev"
    
    # 显示访问信息
    show_access_info "dev"
}

# 初始化并启动生产环境
init_prod_environment() {
    log "初始化并启动生产环境..."
    
    # 检查环境变量文件
    if [ ! -f "docker/prod/.env.prod" ]; then
        warn "生产环境配置文件 docker/prod/.env.prod 不存在"
        info "请复制 docker/prod/.env.prod.example 为 docker/prod/.env.prod 并修改相应配置"
        read -p "是否现在创建配置文件? (y/N): " create_env
        if [[ "$create_env" =~ ^([yY][eE][sS]|[yY])$ ]]; then
            cp docker/prod/.env.prod.example docker/prod/.env.prod
            info "已创建 docker/prod/.env.prod 配置文件，请编辑后重新运行"
            exit 1
        else
            exit 1
        fi
    fi
    
    # 使用docker-manager.sh创建并启动所有服务
    $DOCKER_SCRIPTS_DIR/docker-manager.sh up prod
    
    # 等待服务启动
    info "等待服务启动（这可能需要几分钟）..."
    sleep 30
    
    # 健康检查
    check_services_health "prod"
    
    # 显示访问信息
    show_access_info "prod"
}

# 检查服务健康状态
check_services_health() {
    local env="$1"
    
    info "检查服务健康状态..."
    
    # 使用专门的健康检查脚本
    $DOCKER_SCRIPTS_DIR/health-check.sh -e "$env"
}

# 显示访问信息
show_access_info() {
    local env="$1"
    
    echo
    echo "============================================================================="
    echo -e "${GREEN}🎉 $PROJECT_NAME v$VERSION 启动成功！${NC}"
    echo "============================================================================="
    
    if [ "$env" = "dev" ]; then
        echo
        echo "🔗 开发环境访问地址:"
        echo "   应用服务: http://localhost:8080/api"
        echo "   API文档: http://localhost:8080/swagger-ui.html"
        echo "   健康检查: http://localhost:8080/api/health/check"
        echo "   Druid监控: http://localhost:8080/druid"
        echo "   Nginx代理: http://localhost"
        echo
        echo "📊 管理界面:"
        echo "   Kafka UI: http://localhost:8090"
        echo
        echo "🔌 数据库连接:"
        echo "   MySQL: localhost:3306 (用户名: scaffold, 密码: scaffold123)"
        echo "   Redis: localhost:6379"
        echo "   Kafka: localhost:9092"
        echo
        echo "📖 默认账户:"
        echo "   用户名: admin"
        echo "   密码: admin123"
    else
        echo
        echo "🔗 生产环境访问地址:"
        echo "   负载均衡: http://localhost"
        echo "   应用实例1: http://localhost:8081/api"
        echo "   应用实例2: http://localhost:8082/api"
        echo "   应用实例3: http://localhost:8083/api"
        echo "   健康检查: http://localhost:8081/api/health/check"
        echo
        echo "🔌 数据库连接:"
        echo "   MySQL主库: localhost:3306"
        echo "   MySQL从库: localhost:3307"
        echo "   Redis主节点: localhost:6379"
        echo "   Redis从节点: localhost:6380"
        echo "   Redis哨兵: localhost:26379,26380,26381"
        echo "   Kafka集群: localhost:9092,9093,9094"
    fi
    
    echo
    echo "⚡ 管理命令:"
    echo "   查看状态: ./scripts/manage.sh status -e $env"
    echo "   查看日志: ./scripts/manage.sh logs -e $env"
    echo "   停止服务: ./scripts/manage.sh stop -e $env"
    echo "   重启服务: ./scripts/manage.sh restart -e $env"
    echo
    echo "🐳 Docker管理:"
    echo "   查看容器: ./scripts/docker-manager.sh ps $env"
    echo "   容器状态: ./scripts/docker-manager.sh status $env"
    echo "   进入容器: ./scripts/docker-manager.sh exec $env <容器名> bash"
    echo
    echo "============================================================================="
}

# 主函数
main() {
    # 解析命令行参数
    parse_args "$@"
    
    # 显示Logo
    show_logo
    echo -e "${GREEN}欢迎使用 $PROJECT_NAME v$VERSION${NC}"
    echo
    
    # 检查依赖
    check_dependencies
    
    # 选择环境
    show_environment_menu
    
    # 检查端口占用
    check_port_occupancy "$ENVIRONMENT"
    
    # 启动相应环境
    if [ "$ENVIRONMENT" = "dev" ]; then
        init_dev_environment
    else
        init_prod_environment
    fi
}

# 捕获中断信号
trap 'echo -e "\n${YELLOW}启动被中断${NC}"; exit 1' INT

# 执行主函数
main "$@"