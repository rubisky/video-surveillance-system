# 视频侦查系统大模型

## 项目简介

视频侦查系统大模型是一个基于最新AI大模型技术的智能视频监控分析平台。系统集成了人脸识别、人体识别、步态识别、车辆识别、行为分析等多种AI分析功能，支持多种视频协议接入，提供实时监控、智能检索、布控管理等完整的视频侦查解决方案。

## 核心特性

### 🧠 AI大模型分析
- **人脸识别**: 高精度人脸检测、年龄性别识别、人脸特征提取
- **人体识别**: 人体检测、姿态识别、衣着特征分析
- **步态识别**: 步态特征提取和识别
- **车辆识别**: 车辆类型、颜色、车牌识别
- **行为分析**: 异常行为检测和分类

### 📹 视频接入支持
- **RTSP流**: 标准RTSP视频流接入
- **RTMP流**: RTMP视频流接入
- **GB28181**: 国标协议接入
- **HTTP流**: HTTP视频流接入
- **离线视频**: 视频文件上传分析

### 🔍 智能业务功能
- **实时监控**: 多路视频实时监控
- **智能检索**: 多维度目标检索
- **布控管理**: 目标布控和实时预警
- **任务管理**: AI分析任务全生命周期管理
- **设备管理**: 监控设备统一管理

### 🏗️ 技术架构
- **前端**: Vue.js 3 + TypeScript + Element Plus
- **后端**: Spring Boot 3.x + Java 17 + MyBatis Plus
- **数据库**: MySQL 8.0 + Redis + Elasticsearch
- **AI引擎**: Python + PyTorch/TensorFlow + OpenCV
- **部署**: Docker + Docker Compose

## 系统架构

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

## 快速开始

### 环境要求
- **Docker**: 24.0+
- **Docker Compose**: 2.0+
- **操作系统**: Linux/Windows/macOS

### 启动系统

```bash
# 1. 克隆项目
git clone https://github.com/your-org/video-surveillance-system.git
cd video-surveillance-system

# 2. 配置环境变量
cp .env.example .env
# 编辑 .env 文件，配置相关参数

# 3. 启动系统
./start.sh

# 4. 访问系统
# Web界面: http://localhost
# 默认账号: admin / admin123
```

### 停止系统

```bash
./stop.sh
```

## 功能演示

### 1. 实时监控
支持多路视频流实时监控，支持画面分割、全屏显示、云台控制等功能。

### 2. 智能检索
- **人脸检索**: 上传人脸图片，检索相似人脸
- **人体检索**: 按衣着、姿态等特征检索人体
- **车辆检索**: 按车型、颜色、车牌检索车辆
- **行为检索**: 按行为类型检索异常行为

### 3. AI分析任务
- **任务创建**: 灵活配置AI分析任务
- **任务监控**: 实时监控任务执行状态
- **结果查看**: 详细分析结果展示
- **任务调度**: 支持定时和触发式任务

### 4. 布控管理
- **目标布控**: 设置布控目标和规则
- **实时预警**: 目标出现时实时预警
- **预警处理**: 预警信息确认和处理
- **布控统计**: 布控效果统计分析

## API文档

系统提供完整的RESTful API接口，支持Swagger在线文档：

```
API文档地址: http://localhost/swagger-ui.html
```

### 主要API接口

#### 认证相关
```bash
# 用户登录
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}

# 获取用户信息
GET /api/auth/getInfo
```

#### 设备管理
```bash
# 获取设备列表
GET /api/device/list?pageNum=1&pageSize=10

# 添加设备
POST /api/device
{
  "deviceCode": "CAM001",
  "deviceName": "测试摄像头",
  "rtspUrl": "rtsp://example.com/stream"
}

# 检测设备状态
POST /api/device/check-status/1
```

#### AI任务管理
```bash
# 获取任务列表
GET /api/ai-task/list?pageNum=1&pageSize=10

# 创建任务
POST /api/ai-task
{
  "taskCode": "TASK001",
  "taskName": "人脸检测任务",
  "taskType": 0,
  "deviceIds": "1,2,3"
}

# 启动任务
POST /api/ai-task/start/1

# 获取任务结果
GET /api/ai-task/result/1
```

#### 智能检索
```bash
# 人脸检索
POST /api/search/face
{
  "image": "base64编码的图片",
  "threshold": 0.8
}

# 车辆检索
POST /api/search/vehicle
{
  "type": "car",
  "color": "white",
  "startTime": "2024-01-01 00:00:00",
  "endTime": "2024-01-01 23:59:59"
}
```

## 部署指南

### Docker部署（推荐）

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 传统部署

#### 后端部署
```bash
cd backend
# 构建项目
./mvnw clean package -DskipTests

# 启动应用
java -jar target/video-surveillance-*.jar
```

#### 前端部署
```bash
cd frontend
# 安装依赖
npm install

# 构建生产版本
npm run build

# 启动服务
npm run preview
```

#### AI引擎部署
```bash
cd ai-engine
# 安装依赖
pip install -r requirements.txt

# 启动服务
python app.py
```

## 系统监控

### 监控指标
- **系统指标**: CPU、内存、磁盘、网络使用率
- **应用指标**: 请求响应时间、错误率、并发数
- **业务指标**: 设备在线率、AI任务成功率、识别准确率

### 监控面板
- **Grafana**: http://localhost:3000 (admin/admin123)
- **Prometheus**: http://localhost:9090

## 安全特性

### 认证授权
- **JWT认证**: 基于JWT的无状态认证
- **RBAC权限**: 基于角色的访问控制
- **多因素认证**: 支持短信、邮箱验证码

### 数据安全
- **数据加密**: 敏感数据加密存储
- **传输加密**: HTTPS/TLS传输加密
- **SQL注入防护**: 参数化查询防注入
- **XSS防护**: 输入输出过滤和转义

### 系统安全
- **API限流**: 防止API滥用和攻击
- **审计日志**: 完整的操作审计记录
- **安全扫描**: 定期安全漏洞扫描

## 性能优化

### 前端优化
- **代码分割**: 路由级别的代码分割
- **懒加载**: 组件和图片懒加载
- **缓存策略**: 静态资源缓存优化
- **CDN加速**: 静态资源CDN分发

### 后端优化
- **数据库优化**: 索引优化、查询优化
- **缓存策略**: Redis多级缓存
- **连接池**: 数据库连接池管理
- **异步处理**: 异步任务队列处理

### AI引擎优化
- **模型优化**: 模型量化和剪枝
- **批处理**: 批量推理优化
- **GPU加速**: CUDA并行计算
- **内存管理**: 智能内存池管理

## 扩展性

### 水平扩展
- **微服务架构**: 服务独立部署和扩展
- **负载均衡**: 多层负载均衡支持
- **数据库分片**: 支持数据库水平分片
- **缓存集群**: Redis集群部署

### 垂直扩展
- **硬件升级**: 支持硬件资源动态扩展
- **配置优化**: 动态配置调整
- **算法升级**: AI算法模型热更新
- **功能扩展**: 插件式功能扩展

## 技术支持

### 技术文档
- [部署指南](deploy/README.md)
- [API文档](http://localhost/swagger-ui.html)
- [运维手册](docs/ops-manual.md)
- [用户手册](docs/user-manual.md)

### 支持方式
- **邮箱支持**: support@videosurveillance.com
- **文档支持**: 提供详细的技术文档
- **培训支持**: 提供系统使用培训

## 项目结构

```
video-surveillance-system/
├── backend/                    # 后端服务
│   ├── src/main/java/com/videosurveillance/
│   │   ├── controller/         # 控制器层
│   │   ├── service/           # 服务层
│   │   ├── repository/        # 数据访问层
│   │   ├── entity/            # 实体类
│   │   └── common/            # 公共组件
│   ├── pom.xml                # Maven配置
│   └── Dockerfile             # Docker镜像构建
│
├── frontend/                   # 前端应用
│   ├── src/
│   │   ├── views/             # 页面组件
│   │   ├── components/        # 公共组件
│   │   ├── stores/            # 状态管理
│   │   ├── api/               # API接口
│   │   └── utils/             # 工具函数
│   ├── package.json           # Node.js依赖
│   └── Dockerfile             # Docker镜像构建
│
├── ai-engine/                  # AI引擎
│   ├── app.py                 # 主应用文件
│   ├── requirements.txt       # Python依赖
│   └── Dockerfile             # Docker镜像构建
│
├── deploy/                     # 部署配置
│   ├── nginx.conf             # Nginx配置
│   ├── mysql.cnf              # MySQL配置
│   └── README.md              # 部署指南
│
├── docker-compose.yml          # Docker Compose配置
├── start.sh                    # 启动脚本
├── stop.sh                     # 停止脚本
└── README.md                   # 项目说明
```

## 更新日志

### v1.0.0 (2024-12-28)
- ✅ 初始版本发布
- ✅ 基础视频监控功能
- ✅ AI分析功能（人脸、人体、车辆、行为）
- ✅ 智能检索功能
- ✅ 布控管理功能
- ✅ 用户权限管理
- ✅ Docker容器化部署

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 致谢

感谢所有参与本项目的开发人员和测试人员，特别感谢开源社区提供的优秀框架和工具。

---

**视频侦查系统大模型 - 让AI守护安全**