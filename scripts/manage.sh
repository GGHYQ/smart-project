#!/bin/bash

# =============================================================================
# Smart Scaffold 项目管理脚本
# 功能：提供项目管理核心操作
# 作者：架构师团队
# 版本：1.0.0
# =============================================================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 项目信息
PROJECT_NAME="smart-scaffold"
VERSION="1.0.0"

# 默认环境
ENVIRONMENT="dev"

# Docker脚本路径
DOCKER_SCRIPTS_DIR="../docker/scripts"

# 日志函数
log() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] $1${NC}"
}

warn() {
    echo -e "${YELLOW}[$(date +'%Y-%m-%d %H:%M:%S')] WARNING: $1${NC}"
}

error() {
    echo -e "${RED}[$(date +'%Y-%m-%d %H:%M:%S')] ERROR: $1${NC}"
}

info() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')] INFO: $1${NC}"
}

# 显示帮助信息
show_help() {
    cat << EOF
=============================================================================
Smart Scaffold 项目管理脚本 v${VERSION}
=============================================================================

用法: $0 [命令] [选项]

命令:
  start           启动服务 (默认开发环境)
  stop            停止服务
  restart         重启服务
  status          查看服务状态
  logs            查看日志
  rebuild_app     快速重建应用服务
  exec            在容器中执行命令
  health          健康检查

选项:
  -e, --env       指定环境 (dev/prod, 默认: dev)
  -s, --service   指定服务名称 (可选)
  -f, --follow    跟踪日志输出
  -h, --help      显示帮助信息

示例:
  $0 start                    # 启动开发环境
  $0 start -e prod            # 启动生产环境
  $0 logs -s mysql            # 查看MySQL日志
  $0 logs -f                  # 跟踪所有日志
  $0 rebuild_app -e dev       # 快速重建开发环境应用服务
  $0 exec mysql "mysql -u root -p"  # 在mysql容器中执行命令

=============================================================================
EOF
}

# 检查Docker和Docker Compose
check_dependencies() {
    info "检查依赖项..."
    
    if ! command -v docker &> /dev/null; then
        error "Docker未安装，请先安装Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        error "Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
    
    log "依赖项检查完成"
}

# 启动服务
start_service() {
    log "启动 $ENVIRONMENT 环境服务..."
    
    # 使用docker-manager.sh启动服务
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh start prod
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh start dev
    fi
    
    log "服务启动完成"
}

# 停止服务
stop_service() {
    log "停止 $ENVIRONMENT 环境服务..."
    
    # 使用docker-manager.sh停止服务
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh stop prod
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh stop dev
    fi
    
    log "服务停止完成"
}

# 重启服务
restart_service() {
    log "重启 $ENVIRONMENT 环境服务..."
    
    # 使用docker-manager.sh重启服务
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh restart prod
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh restart dev
    fi
    
    log "服务重启完成"
}

# 查看服务状态
show_status() {
    info "查看 $ENVIRONMENT 环境服务状态..."
    
    # 使用docker-manager.sh查看状态
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh status prod
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh status dev
    fi
}

# 查看日志
show_logs() {
    local service_name="$1"
    local follow="$2"
    
    info "查看 $ENVIRONMENT 环境日志..."
    
    # 使用docker-manager.sh查看日志
    if [ "$ENVIRONMENT" = "prod" ]; then
        if [ -n "$service_name" ]; then
            if [ "$follow" = "true" ]; then
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs prod "$service_name"
            else
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs prod "$service_name"
            fi
        else
            if [ "$follow" = "true" ]; then
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs prod
            else
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs prod
            fi
        fi
    else
        if [ -n "$service_name" ]; then
            if [ "$follow" = "true" ]; then
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs dev "$service_name"
            else
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs dev "$service_name"
            fi
        else
            if [ "$follow" = "true" ]; then
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs dev
            else
                $DOCKER_SCRIPTS_DIR/docker-manager.sh logs dev
            fi
        fi
    fi
}

# 快速重建应用服务
rebuild_app() {
    log "快速重建 $ENVIRONMENT 环境应用服务..."
    
    # 使用docker-manager.sh重建应用服务
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh rebuild prod app-1 app-2 app-3
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh rebuild dev app
    fi
    
    log "应用服务重建完成"
}

# 在容器中执行命令
exec_command() {
    local service="$1"
    local command="$2"
    
    if [ -z "$service" ]; then
        error "请指定服务名称"
        exit 1
    fi
    
    if [ -z "$command" ]; then
        error "请指定要执行的命令"
        exit 1
    fi
    
    info "在 $ENVIRONMENT 环境的 $service 服务中执行命令: $command"
    
    # 使用docker-manager.sh执行命令
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/docker-manager.sh exec prod "$service" "$command"
    else
        $DOCKER_SCRIPTS_DIR/docker-manager.sh exec dev "$service" "$command"
    fi
}

# 健康检查
health_check() {
    log "执行健康检查..."
    
    # 使用专门的健康检查脚本
    if [ "$ENVIRONMENT" = "prod" ]; then
        $DOCKER_SCRIPTS_DIR/health-check.sh -e prod
    else
        $DOCKER_SCRIPTS_DIR/health-check.sh -e dev
    fi
}

# 解析命令行参数
parse_args() {
    while [[ $# -gt 0 ]]; do
        case $1 in
            -e|--env)
                ENVIRONMENT="$2"
                shift 2
                ;;
            -s|--service)
                SERVICE_NAME="$2"
                shift 2
                ;;
            -f|--follow)
                FOLLOW_LOGS="true"
                shift
                ;;
            -h|--help)
                show_help
                exit 0
                ;;
            *)
                break
                ;;
        esac
    done
}

# 主函数
main() {
    # 检查依赖
    check_dependencies
    
    # 解析参数
    parse_args "$@"
    
    # 获取命令
    local command="$1"
    shift || true
    
    case "$command" in
        start)
            start_service
            ;;
        stop)
            stop_service
            ;;
        restart)
            restart_service
            ;;
        status)
            show_status
            ;;
        logs)
            show_logs "$SERVICE_NAME" "$FOLLOW_LOGS"
            ;;
        rebuild_app)
            rebuild_app
            ;;
        exec)
            exec_command "$1" "$2"
            ;;
        health)
            health_check
            ;;
        *)
            error "未知命令: $command"
            show_help
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"