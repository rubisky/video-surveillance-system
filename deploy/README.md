# 视频侦查系统大模型部署指南

## 系统概述

视频侦查系统大模型是一个基于Spring Boot 3.x、Vue.js 3和AI大模型技术的智能视频监控分析平台。系统支持人脸识别、人体识别、步态识别、车辆识别、行为分析等多种AI分析功能，并提供实时监控、智能检索、布控管理等完整的视频侦查解决方案。

## 系统架构

### 技术栈

#### 后端技术栈
- **框架**: Spring Boot 3.x + Java 17
- **数据库**: MyBatis Plus + MySQL 8.0
- **缓存**: Redis 6.x
- **搜索引擎**: Elasticsearch 8.x
- **消息队列**: RabbitMQ
- **容器化**: Docker + Docker Compose

#### 前端技术栈
- **框架**: Vue.js 3 + TypeScript
- **UI组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **图表**: ECharts

#### AI技术栈
- **深度学习框架**: PyTorch / TensorFlow
- **模型优化**: TensorRT
- **向量数据库**: Milvus
- **图像处理**: OpenCV
- **视频处理**: FFmpeg

### 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                    Load Balancer / Nginx                    │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                   Web Application                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │   Vue.js    │  │   Vue.js    │  │   Vue.js    │         │
│  │  Frontend   │  │  Frontend   │  │  Frontend   │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                    API Gateway                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │Spring Boot  │  │Spring Boot  │  │Spring Boot  │         │
│  │  Backend    │  │  Backend    │  │  Backend    │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                   Data Layer                                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │   MySQL     │  │    Redis    │  │Elasticsearch│         │
│  │  Database   │  │    Cache    │  │   Search    │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │   Milvus    │  │  RabbitMQ   │  │   MinIO     │         │
│  │    Vector   │  │   Message   │  │   Storage   │         │
│  │  Database   │  │    Queue    │  │             │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
└─────────────────────────────────────────────────────────────┘
```

## 环境要求

### 硬件要求

#### 最低配置
- **CPU**: 8核心 2.4GHz
- **内存**: 16GB RAM
- **存储**: 500GB SSD
- **网络**: 千兆网络

#### 推荐配置
- **CPU**: 16核心 3.0GHz
- **内存**: 32GB RAM
- **存储**: 1TB NVMe SSD
- **网络**: 万兆网络
- **GPU**: NVIDIA RTX 4090 (用于AI推理加速)

### 软件要求

#### 操作系统
- **推荐**: Ubuntu 22.04 LTS / CentOS 8
- **支持**: Linux x86_64

#### 依赖软件
- **Docker**: 24.0+
- **Docker Compose**: 2.0+
- **Java**: OpenJDK 17
- **Node.js**: 18.x+
- **Python**: 3.9+
- **NVIDIA驱动**: 525+ (如果使用GPU)

## 部署准备

### 1. 服务器准备

```bash
# 更新系统
sudo apt update && sudo apt upgrade -y

# 安装基础工具
sudo apt install -y curl wget git vim htop net-tools

# 配置时区
sudo timedatectl set-timezone Asia/Shanghai
```

### 2. 安装Docker

```bash
# 卸载旧版本
sudo apt remove docker docker-engine docker.io containerd runc

# 安装依赖
sudo apt install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# 添加Docker官方GPG密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 设置仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装Docker
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# 配置Docker镜像加速
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json <<-'EOF'
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com"
  ],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "100m",
    "max-file": "3"
  }
}
EOF

# 重启Docker
sudo systemctl daemon-reload
sudo systemctl restart docker

# 添加用户到docker组
sudo usermod -aG docker $USER
```

### 3. 安装NVIDIA Docker (如果使用GPU)

```bash
# 添加NVIDIA Docker仓库
distribution=$(. /etc/os-release;echo $ID$VERSION_ID)
curl -s -L https://nvidia.github.io/nvidia-docker/gpgkey | sudo apt-key add -
curl -s -L https://nvidia.github.io/nvidia-docker/$distribution/nvidia-docker.list | sudo tee /etc/apt/sources.list.d/nvidia-docker.list

# 安装nvidia-docker2
sudo apt update
sudo apt install -y nvidia-docker2

# 重启Docker
sudo systemctl restart docker
```

### 4. 安装其他依赖

```bash
# 安装Java 17
sudo apt install -y openjdk-17-jdk

# 安装Node.js 18
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs

# 安装Python 3和pip
sudo apt install -y python3 python3-pip

# 安装Nginx
sudo apt install -y nginx
```

## 系统部署

### 1. 获取项目代码

```bash
# 克隆项目
git clone https://github.com/your-org/video-surveillance-system.git
cd video-surveillance-system

# 设置权限
chmod -R 755 .
```

### 2. 配置环境变量

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑环境变量
vim .env
```

#### 环境变量配置示例

```bash
# 基础配置
APP_NAME=VideoSurveillance
APP_ENV=production
APP_DEBUG=false

# 数据库配置
DB_HOST=mysql
DB_PORT=3306
DB_DATABASE=videosurveillance
DB_USERNAME=root
DB_PASSWORD=your_secure_password

# Redis配置
REDIS_HOST=redis
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# JWT配置
JWT_SECRET=your_jwt_secret_key
JWT_TTL=1440

# 文件存储配置
FILESYSTEM_DISK=minio
MINIO_ENDPOINT=http://minio:9000
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin123
MINIO_BUCKET=videos

# AI服务配置
AI_SERVICE_URL=http://ai-engine:5000
AI_MODEL_PATH=/app/models
AI_GPU_ENABLED=true

# 视频流配置
RTSP_TIMEOUT=30000
VIDEO_MAX_SIZE=104857600
VIDEO_FORMATS=mp4,avi,mkv,mov

# 系统配置
ADMIN_USERNAME=admin
ADMIN_PASSWORD=admin123
ADMIN_EMAIL=admin@example.com
```

### 3. 启动基础服务

```bash
# 启动基础服务（数据库、缓存、消息队列等）
docker-compose -f docker-compose.base.yml up -d

# 等待服务启动
sleep 30

# 检查服务状态
docker-compose -f docker-compose.base.yml ps
```

### 4. 部署后端服务

#### 方式一：Docker部署（推荐）

```bash
# 构建后端镜像
docker-compose -f docker-compose.backend.yml build

# 启动后端服务
docker-compose -f docker-compose.backend.yml up -d
```

#### 方式二：直接部署

```bash
# 进入后端目录
cd backend

# 构建项目
./mvnw clean package -DskipTests

# 启动应用
java -jar target/video-surveillance-*.jar
```

### 5. 部署前端服务

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 构建生产版本
npm run build

# 启动前端服务
npm run preview
```

### 6. 部署AI引擎

```bash
# 构建AI引擎镜像
docker-compose -f docker-compose.ai.yml build

# 启动AI引擎
docker-compose -f docker-compose.ai.yml up -d
```

### 7. 配置Nginx反向代理

```nginx
# /etc/nginx/sites-available/videosurveillance
server {
    listen 80;
    server_name your-domain.com;
    
    # 前端静态资源
    location / {
        proxy_pass http://localhost:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # API接口
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
    
    # WebSocket支持
    location /ws/ {
        proxy_pass http://localhost:8080/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # 文件上传
    client_max_body_size 100M;
}
```

```bash
# 启用站点
sudo ln -s /etc/nginx/sites-available/videosurveillance /etc/nginx/sites-enabled/

# 测试配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

## 系统配置

### 1. 数据库初始化

```bash
# 进入MySQL容器
docker exec -it mysql bash

# 登录MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE IF NOT EXISTS videosurveillance CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 退出MySQL
exit
```

### 2. 初始化数据

```bash
# 执行数据库迁移
docker exec -it backend java -jar app.jar --spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=update

# 或者手动执行SQL脚本
docker exec -i mysql mysql -u root -p videosurveillance < sql/init.sql
```

### 3. 配置MinIO对象存储

```bash
# 进入MinIO容器
docker exec -it minio bash

# 创建存储桶
mc alias set local http://localhost:9000 minioadmin minioadmin123
mc mb local/videos
mc policy set public local/videos
```

### 4. 配置AI模型

```bash
# 下载AI模型
cd ai-engine/models
wget https://github.com/your-org/ai-models/releases/download/v1.0/face_detection_v1.onnx
wget https://github.com/your-org/ai-models/releases/download/v1.0/person_detection_v1.onnx
wget https://github.com/your-org/ai-models/releases/download/v1.0/vehicle_detection_v1.onnx

# 设置权限
chmod 644 *.onnx
```

## 系统验证

### 1. 检查服务状态

```bash
# 检查容器状态
docker ps

# 检查服务日志
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f ai-engine
```

### 2. 测试API接口

```bash
# 测试后端API
curl -X GET http://localhost:8080/api/actuator/health

# 测试登录接口
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 3. 访问系统

- **Web界面**: http://your-domain.com
- **默认账号**: admin / admin123
- **API文档**: http://your-domain.com/swagger-ui.html

## 性能优化

### 1. 数据库优化

```sql
-- 创建索引
CREATE INDEX idx_device_status ON device_camera(status);
CREATE INDEX idx_task_status ON ai_task(status);
CREATE INDEX idx_alert_time ON alert_record(create_time);

-- 优化表结构
ALTER TABLE device_camera ENGINE=InnoDB ROW_FORMAT=DYNAMIC;
ALTER TABLE ai_task ENGINE=InnoDB ROW_FORMAT=DYNAMIC;
```

### 2. Redis优化

```bash
# 配置Redis持久化
docker exec -it redis redis-cli config set save "900 1 300 10 60 10000"
docker exec -it redis redis-cli config set maxmemory 2gb
docker exec -it redis redis-cli config set maxmemory-policy allkeys-lru
```

### 3. JVM优化

```bash
# 启动参数
java -Xms2g -Xmx4g \
     -XX:+UseG1GC \
     -XX:+UseStringDeduplication \
     -XX:MaxGCPauseMillis=200 \
     -jar video-surveillance.jar
```

## 监控和维护

### 1. 系统监控

```bash
# 安装监控工具
docker-compose -f docker-compose.monitoring.yml up -d

# 访问监控面板
# Grafana: http://localhost:3000 (admin/admin)
# Prometheus: http://localhost:9090
```

### 2. 日志管理

```bash
# 查看系统日志
docker-compose logs -f --tail=100 backend

# 清理日志
docker system prune -f
docker volume prune -f
```

### 3. 备份策略

```bash
# 数据库备份
docker exec mysql mysqldump -u root -p videosurveillance > backup_$(date +%Y%m%d).sql

# 文件备份
tar -czf files_backup_$(date +%Y%m%d).tar.gz /data/videosurveillance/
```

## 故障排除

### 常见问题

#### 1. 服务启动失败

```bash
# 检查端口占用
netstat -tulnp | grep 8080

# 检查容器日志
docker-compose logs backend

# 重启服务
docker-compose restart backend
```

#### 2. 数据库连接失败

```bash
# 检查数据库容器
docker ps | grep mysql

# 检查网络连接
docker network ls
docker network inspect videosurveillance_default
```

#### 3. AI引擎异常

```bash
# 检查GPU驱动
nvidia-smi

# 检查CUDA版本
nvidia-docker run --rm nvidia/cuda:11.8.0-base-ubuntu22.04 nvidia-smi

# 重启AI引擎
docker-compose restart ai-engine
```

#### 4. 前端访问异常

```bash
# 检查前端构建
npm run build

# 检查Nginx配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

## 安全建议

### 1. 网络安全

```bash
# 配置防火墙
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 22/tcp
sudo ufw enable

# 配置SSL证书
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

### 2. 数据安全

```bash
# 数据库加密
ALTER TABLE user ENCRYPTION='Y';

# 文件加密
gpg -c sensitive_data.sql
```

### 3. 访问控制

```bash
# 修改默认密码
docker exec -it backend mysql -u root -p
ALTER USER 'root'@'%' IDENTIFIED BY 'new_secure_password';

# 限制IP访问
docker exec -it backend mysql -u root -p
CREATE USER 'app_user'@'172.16.0.0/255.240.0.0' IDENTIFIED BY 'secure_password';
```

## 扩展部署

### 1. 集群部署

```yaml
# docker-compose.cluster.yml
version: '3.8'
services:
  backend-1:
    image: video-surveillance-backend:latest
    environment:
      - SERVER_PORT=8080
      - SPRING_PROFILES_ACTIVE=cluster
    
  backend-2:
    image: video-surveillance-backend:latest
    environment:
      - SERVER_PORT=8081
      - SPRING_PROFILES_ACTIVE=cluster
```

### 2. 微服务部署

```bash
# 启动各个微服务
docker-compose -f docker-compose.user.yml up -d
docker-compose -f docker-compose.device.yml up -d
docker-compose -f docker-compose.ai.yml up -d
```

### 3. 云部署

```bash
# AWS部署
aws cloudformation create-stack \
  --stack-name video-surveillance \
  --template-body file://aws-cloudformation.yml

# Kubernetes部署
kubectl apply -f k8s-deployment.yml
```

## 联系方式

- **技术支持**: support@videosurveillance.com
- **文档更新**: https://github.com/your-org/video-surveillance-system
- **问题反馈**: https://github.com/your-org/video-surveillance-system/issues

## 版本历史

- **v1.0.0**: 初始版本发布
  - 基础视频监控功能
  - AI分析功能
  - 用户管理功能

- **v1.1.0**: 功能增强
  - 实时分析优化
  - 集群部署支持
  - 性能监控

- **v1.2.0**: 安全增强
  - SSL/TLS支持
  - 访问控制优化
  - 审计日志