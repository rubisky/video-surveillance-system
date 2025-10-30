#!/bin/bash

# 视频侦查系统大模型启动脚本

echo "=========================================="
echo "视频侦查系统大模型 - 启动脚本"
echo "=========================================="
echo ""

# 检查Docker和Docker Compose是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误: Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

# 检查环境变量文件
if [ ! -f ".env" ]; then
    echo "错误: .env文件不存在，请复制.env.example为.env并配置"
    exit 1
fi

# 创建必要的目录
echo "创建必要的目录..."
mkdir -p backend/logs
mkdir -p backend/upload
mkdir -p ai-engine/logs
mkdir -p ai-engine/models
mkdir -p ai-engine/data
mkdir -p mysql/data
mkdir -p redis/data
mkdir -p elasticsearch/data
mkdir -p minio/data
mkdir -p prometheus/data
mkdir -p grafana/data

echo "目录创建完成"
echo ""

# 启动基础服务
echo "启动基础服务 (MySQL, Redis, Elasticsearch, MinIO, RabbitMQ)..."
docker-compose up -d mysql redis elasticsearch minio rabbitmq

echo "等待基础服务启动..."
sleep 30

echo ""

# 启动后端服务
echo "启动后端服务..."
docker-compose up -d backend

echo "等待后端服务启动..."
sleep 20

echo ""

# 启动AI引擎
echo "启动AI引擎..."
docker-compose up -d ai-engine

echo "等待AI引擎启动..."
sleep 20

echo ""

# 启动前端服务
echo "启动前端服务..."
docker-compose up -d frontend

echo "等待前端服务启动..."
sleep 10

echo ""

# 启动监控服务
echo "启动监控服务 (Prometheus, Grafana)..."
docker-compose up -d prometheus grafana

echo "等待监控服务启动..."
sleep 10

echo ""

# 启动Nginx
echo "启动Nginx反向代理..."
docker-compose up -d nginx

echo ""

# 检查服务状态
echo "检查服务状态..."
docker-compose ps

echo ""
echo "=========================================="
echo "视频侦查系统大模型启动完成！"
echo "=========================================="
echo ""
echo "访问地址:"
echo "  Web界面: http://localhost"
echo "  API文档: http://localhost/swagger-ui.html"
echo "  监控面板: http://localhost:3000 (admin/admin123)"
echo ""
echo "默认账号:"
echo "  用户名: admin"
echo "  密码: admin123"
echo ""
echo "Docker命令:"
echo "  查看日志: docker-compose logs -f [服务名]"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart [服务名]"
echo ""
echo "=========================================="