# 视频侦查系统大模型 - 项目文件清单

## 项目概览

本项目是一个完整的视频侦查系统大模型，包含前端、后端、AI引擎、部署配置等所有必要的组件和文档。

## 文件结构

```
video-surveillance-system/
├── backend/                           # 后端服务
│   ├── src/main/java/com/videosurveillance/
│   │   ├── VideoSurveillanceApplication.java    # 主启动类
│   │   ├── controller/
│   │   │   ├── BaseController.java              # 基础控制器
│   │   │   ├── SysUserController.java           # 用户管理控制器
│   │   │   ├── DeviceCameraController.java      # 设备管理控制器
│   │   │   └── AiTaskController.java            # AI任务控制器
│   │   ├── service/
│   │   │   ├── SysUserService.java              # 用户服务接口
│   │   │   ├── DeviceCameraService.java         # 设备服务接口
│   │   │   ├── AiTaskService.java               # AI任务服务接口
│   │   │   ├── AiEngineService.java             # AI引擎服务接口
│   │   │   └── impl/
│   │   │       ├── SysUserServiceImpl.java      # 用户服务实现
│   │   │       ├── DeviceCameraServiceImpl.java # 设备服务实现
│   │   │       ├── AiTaskServiceImpl.java       # AI任务服务实现
│   │   │       └── AiEngineServiceImpl.java     # AI引擎服务实现
│   │   ├── repository/
│   │   │   ├── SysUserMapper.java               # 用户数据访问
│   │   │   ├── DeviceCameraMapper.java          # 设备数据访问
│   │   │   ├── AiTaskMapper.java                # AI任务数据访问
│   │   │   └── AlertRecordMapper.java           # 预警数据访问
│   │   ├── entity/
│   │   │   ├── BaseEntity.java                  # 基础实体类
│   │   │   ├── SysUser.java                     # 用户实体
│   │   │   ├── DeviceCamera.java                # 设备实体
│   │   │   ├── AiTask.java                      # AI任务实体
│   │   │   └── AlertRecord.java                 # 预警记录实体
│   │   └── common/
│   │       ├── result/
│   │       │   ├── Result.java                  # 统一返回结果
│   │       │   └── ResultCode.java              # 结果码枚举
│   │       ├── constant/
│   │       │   └── UserConstants.java           # 用户常量
│   │       └── utils/
│   │           └── DeviceStatusChecker.java     # 设备状态检测工具
│   ├── resources/
│   │   ├── application.yml                      # 主配置文件
│   │   ├── application-dev.yml                  # 开发环境配置
│   │   └── application-prod.yml                 # 生产环境配置
│   ├── pom.xml                                  # Maven配置文件
│   └── Dockerfile                               # Docker镜像构建
│
├── frontend/                        # 前端应用
│   ├── src/
│   │   ├── main.ts                              # 主入口文件
│   │   ├── App.vue                              # 根组件
│   │   ├── router/index.ts                      # 路由配置
│   │   ├── stores/
│   │   │   ├── user.ts                          # 用户状态管理
│   │   │   └── app.ts                           # 应用状态管理
│   │   ├── api/
│   │   │   ├── auth.ts                          # 认证API
│   │   │   ├── device.ts                        # 设备API
│   │   │   └── aiTask.ts                        # AI任务API
│   │   ├── types/
│   │   │   └── user.ts                          # TypeScript类型定义
│   │   ├── utils/
│   │   │   ├── request.ts                       # HTTP请求工具
│   │   │   ├── auth.ts                          # 认证工具
│   │   │   └── validate.ts                      # 验证工具
│   │   ├── layout/
│   │   │   ├── index.vue                        # 布局组件
│   │   │   └── components/
│   │   │       ├── Sidebar/
│   │   │       │   ├── index.vue                # 侧边栏组件
│   │   │       │   ├── SidebarItem.vue          # 菜单项组件
│   │   │       │   └── Link.vue                 # 链接组件
│   │   │       └── Navbar.vue                   # 顶部导航组件
│   │   └── views/
│   │       ├── Login/index.vue                  # 登录页面
│   │       ├── Dashboard/index.vue              # 控制台页面
│   │       ├── Monitor/index.vue                # 监控页面
│   │       ├── Analysis/index.vue               # 分析页面
│   │       ├── Search/index.vue                 # 检索页面
│   │       ├── Control/index.vue                # 布控页面
│   │       ├── Device/index.vue                 # 设备页面
│   │       ├── AiTask/index.vue                 # AI任务页面
│   │       └── System/index.vue                 # 系统页面
│   ├── package.json                             # Node.js依赖
│   ├── vite.config.ts                           # Vite配置
│   ├── tsconfig.json                            # TypeScript配置
│   ├── index.html                               # HTML入口
│   └── Dockerfile                               # Docker镜像构建
│
├── ai-engine/                       # AI引擎
│   ├── app.py                                  # 主应用文件
│   ├── requirements.txt                        # Python依赖
│   └── Dockerfile                              # Docker镜像构建
│
├── deploy/                          # 部署配置
│   ├── README.md                               # 部署指南
│   ├── nginx.conf                              # Nginx配置
│   ├── mysql.cnf                               # MySQL配置
│   └── redis.conf                              # Redis配置
│
├── sql/                             # 数据库脚本
│   └── init.sql                                # 数据库初始化脚本
│
├── docker-compose.yml               # Docker Compose主配置
├── .env.example                     # 环境变量模板
├── start.sh                         # 启动脚本
├── stop.sh                          # 停止脚本
├── README.md                        # 项目说明文档
├── DELIVERY.md                      # 项目交付文档
└── FILES.md                         # 项目文件清单
```

## 核心文件说明

### 后端核心文件

1. **VideoSurveillanceApplication.java** - Spring Boot应用主启动类
2. **SysUserController.java** - 用户管理控制器，处理用户相关的HTTP请求
3. **DeviceCameraController.java** - 设备管理控制器，处理监控设备相关的HTTP请求
4. **AiTaskController.java** - AI任务控制器，处理AI分析任务相关的HTTP请求
5. **SysUserServiceImpl.java** - 用户服务实现类，实现用户管理业务逻辑
6. **DeviceCameraServiceImpl.java** - 设备服务实现类，实现设备管理业务逻辑
7. **AiTaskServiceImpl.java** - AI任务服务实现类，实现AI任务管理业务逻辑
8. **AiEngineServiceImpl.java** - AI引擎服务实现类，实现与AI引擎的交互
9. **DeviceStatusChecker.java** - 设备状态检测工具类
10. **Result.java** - 统一返回结果类，封装API返回结果

### 前端核心文件

1. **main.ts** - Vue应用主入口文件
2. **App.vue** - 根组件，应用的主要布局
3. **router/index.ts** - 路由配置文件，定义页面路由
4. **user.ts** - 用户状态管理，使用Pinia进行状态管理
5. **app.ts** - 应用状态管理，管理应用全局状态
6. **index.vue** - 布局组件，包含侧边栏和顶部导航
7. **Sidebar/index.vue** - 侧边栏组件，显示菜单导航
8. **request.ts** - HTTP请求工具，封装Axios请求

### AI引擎核心文件

1. **app.py** - Flask主应用文件，提供AI分析API接口
2. **requirements.txt** - Python依赖包列表

### 部署配置核心文件

1. **docker-compose.yml** - Docker Compose主配置文件
2. **Dockerfile** - 各服务的Docker镜像构建文件
3. **nginx.conf** - Nginx反向代理配置
4. **start.sh** - 系统启动脚本
5. **stop.sh** - 系统停止脚本

### 文档核心文件

1. **README.md** - 项目主要说明文档
2. **DELIVERY.md** - 项目交付文档
3. **deploy/README.md** - 详细部署指南

## 技术栈

### 后端技术栈
- **框架**: Spring Boot 3.x + Java 17
- **数据库**: MyBatis Plus + MySQL 8.0
- **缓存**: Redis 6.x
- **搜索引擎**: Elasticsearch 8.x
- **消息队列**: RabbitMQ
- **容器化**: Docker + Docker Compose

### 前端技术栈
- **框架**: Vue.js 3 + TypeScript
- **UI组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **图表**: ECharts

### AI技术栈
- **深度学习框架**: PyTorch / TensorFlow
- **模型优化**: TensorRT
- **向量数据库**: Milvus
- **图像处理**: OpenCV
- **视频处理**: FFmpeg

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
cd backend
mvn clean package
java -jar target/*.jar

# 前端
cd frontend
npm install
npm run build
npm run preview

# AI引擎
cd ai-engine
pip install -r requirements.txt
python app.py
```

## 访问地址

- **Web界面**: http://localhost
- **API文档**: http://localhost/swagger-ui.html
- **监控面板**: http://localhost:3000 (admin/admin123)

## 默认账号

- **用户名**: admin
- **密码**: admin123

## 许可证

本项目采用 MIT 许可证

## 技术支持

如有技术问题，请联系：
- **邮箱**: support@videosurveillance.com
- **文档**: https://github.com/your-org/video-surveillance-system
- **问题反馈**: https://github.com/your-org/video-surveillance-system/issues

---

**视频侦查系统大模型 - 完整的AI视频分析解决方案**