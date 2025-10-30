# 视频侦查系统大模型 - 项目概览

## 项目简介

本项目是一个完整的视频侦查系统大模型，采用最新的AI大模型技术，提供人脸识别、人体识别、步态识别、车辆识别、行为分析等多种智能分析功能。

## 系统架构

### 技术栈
- **前端**: Vue.js 3 + TypeScript + Element Plus
- **后端**: Spring Boot 3.x + Java 17 + MyBatis Plus
- **数据库**: MySQL 8.0 + Redis + Elasticsearch
- **AI引擎**: Python + PyTorch/TensorFlow + OpenCV
- **部署**: Docker + Docker Compose

### 核心模块

#### 1. 用户管理模块
- 用户注册、登录、权限管理
- JWT认证和RBAC权限控制
- 多因素认证支持

#### 2. 设备管理模块
- 监控设备统一管理
- 设备状态实时监控
- 多种视频协议支持（RTSP、RTMP、GB28181）

#### 3. AI分析模块
- 人脸识别和特征提取
- 人体检测和行为分析
- 车辆识别和特征分析
- 实时视频智能分析

#### 4. 智能检索模块
- 多维度目标检索
- 人脸、人体、车辆特征检索
- 行为模式分析检索

#### 5. 布控管理模块
- 目标布控和预警规则
- 实时预警和通知
- 布控效果统计分析

#### 6. 系统管理模块
- 系统配置和参数管理
- 日志审计和监控
- 性能优化和资源管理

## 核心功能

### AI分析功能
- ✅ 人脸检测和识别
- ✅ 人体检测和姿态分析
- ✅ 步态特征识别
- ✅ 车辆检测和分类
- ✅ 车牌识别
- ✅ 异常行为检测
- ✅ 衣着特征分析
- ✅ 实时视频分析

### 业务功能
- ✅ 多路视频实时监控
- ✅ 智能目标检索
- ✅ 目标布控和预警
- ✅ AI任务管理
- ✅ 设备统一管理
- ✅ 用户权限管理

## 技术特性

### 性能指标
- **并发处理**: 支持100+路视频同时分析
- **识别准确率**: 人脸识别准确率 >95%
- **响应时间**: API响应时间 <200ms
- **系统可用性**: 99.9%系统可用性

### 技术优势
- **大模型支持**: 集成最新的深度学习大模型
- **多算法融合**: 多种AI算法协同工作
- **智能优化**: 自适应算法参数优化
- **边缘计算**: 支持边缘设备部署

## 部署方式

### Docker部署（推荐）
```bash
# 启动系统
./start.sh

# 停止系统
./stop.sh
```

### 手动部署
```bash
# 后端
cd backend && mvn clean package && java -jar target/*.jar

# 前端
cd frontend && npm install && npm run build && npm run preview

# AI引擎
cd ai-engine && pip install -r requirements.txt && python app.py
```

## 访问信息

- **Web界面**: http://localhost
- **API文档**: http://localhost/swagger-ui.html
- **监控面板**: http://localhost:3000
- **默认账号**: admin / admin123

## 项目文件

### 核心文件
- `backend/` - Spring Boot后端服务
- `frontend/` - Vue.js前端应用
- `ai-engine/` - Python AI引擎
- `deploy/` - 部署配置文件
- `docker-compose.yml` - Docker Compose配置

### 文档文件
- `README.md` - 项目说明文档
- `DELIVERY.md` - 项目交付文档
- `deploy/README.md` - 详细部署指南
- `FILES.md` - 项目文件清单

### 脚本文件
- `start.sh` - 系统启动脚本
- `stop.sh` - 系统停止脚本
- `.env.example` - 环境变量模板

## 技术支持

### 文档资源
- [部署指南](deploy/README.md)
- [API文档](http://localhost/swagger-ui.html)
- [运维手册](deploy/README.md)

### 联系方式
- **邮箱**: support@videosurveillance.com
- **文档**: https://github.com/your-org/video-surveillance-system

## 许可证

本项目采用 MIT 许可证

---

**视频侦查系统大模型 - 让AI技术守护社会安全**