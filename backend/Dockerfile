FROM openjdk:17-jdk-slim

LABEL maintainer="Video Surveillance System"
LABEL version="1.0.0"
LABEL description="Video Surveillance System Backend"

# 设置工作目录
WORKDIR /app

# 安装必要的工具
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    vim \
    netcat-openbsd \
    && rm -rf /var/lib/apt/lists/*

# 复制Maven构建文件
COPY pom.xml .
COPY src ./src

# 安装Maven
RUN apt-get update && apt-get install -y maven

# 构建应用
RUN mvn clean package -DskipTests

# 复制构建好的jar包
RUN cp target/*.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs /app/upload

# 设置权限
RUN chmod +x /app/app.jar

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动应用
CMD ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]