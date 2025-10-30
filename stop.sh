#!/bin/bash

# 视频侦查系统大模型停止脚本

echo "=========================================="
echo "视频侦查系统大模型 - 停止脚本"
echo "=========================================="
echo ""

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "错误: Docker Compose未安装"
    exit 1
fi

# 停止所有服务
echo "正在停止所有服务..."
docker-compose down

echo ""
echo "=========================================="
echo "视频侦查系统大模型已停止！"
echo "=========================================="
echo ""
echo "如需重新启动，请执行: ./start.sh"
echo ""
echo "=========================================="