# 使用多阶段构建优化镜像大小
# 第一阶段：构建应用
FROM amazoncorretto:17-alpine-jdk AS builder

# 设置工作目录
WORKDIR /app

# 安装Maven
RUN apk add --no-cache maven

# 复制Maven配置文件（先复制pom.xml以利用Docker层缓存）
COPY pom.xml .

# 下载依赖（利用Docker层缓存，加快后续构建）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用（跳过测试以加快构建速度）
RUN mvn clean package -DskipTests

# 第二阶段：运行应用
FROM amazoncorretto:17-alpine AS runtime

# 创建非root用户（提高安全性）
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# 安装必要的工具
RUN apk add --no-cache \
    curl \
    tzdata \
    bash

# 设置时区为上海
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 设置工作目录
WORKDIR /app

# 创建日志目录并设置权限
RUN mkdir -p /app/logs && \
    chown -R appuser:appgroup /app

# 从构建阶段复制jar文件
COPY --from=builder /app/target/smart-scaffold.jar app.jar

# 更改文件所有者
RUN chown appuser:appgroup app.jar

# 切换到非root用户（提高安全性）
USER appuser

# 暴露端口
EXPOSE 8080

# JVM参数（优化内存使用和垃圾回收）
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs/"

# 健康检查（确保应用正常运行）
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/health/check || exit 1

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]