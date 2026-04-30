# EEG-ECG 数据处理平台

一个基于 Vue 3 + Spring Boot 的前后端分离项目，用于脑电/心电及行为数据的采集、处理、结果查看与实验室数据管理。

## 技术栈

### 前端
- **前端框架**: Vue 3.5.24
- **构建工具**: Vite 7.2.4
- **UI 组件库**: Element Plus 2.13.0
- **状态管理**: Pinia 3.0.4
- **路由管理**: Vue Router 4.6.4
- **数据可视化**: ECharts 6.0.0
- **HTTP 客户端**: Axios 1.13.2

### 后端
- **框架**: Spring Boot 2.7.x
- **数据库**: MySQL 8.0 + MyBatis Plus 3.5.x
- **数据处理**: MATLAB + MATLAB Engine API for Java
- **安全**: JWT Token 认证
- **日志**: SLF4J + Logback
- **异常处理**: 自定义异常处理机制
- **Java版本**: JDK 17+


## 项目结构

```
eeg-ecg-platform/
├── backend/                  # Spring Boot 后端项目
│   ├── src/main/java/com/eeg/
│   │   ├── controller/       # REST API 控制器
│   │   ├── service/          # 业务逻辑层
│   │   ├── mapper/           # 数据访问层
│   │   ├── entity/           # 数据库实体类
│   │   ├── dto/              # 数据传输对象
│   │   ├── vo/               # 视图对象
│   │   ├── config/           # 配置类
│   │   ├── interceptor/      # 拦截器
│   │   ├── handler/          # 异常处理器
│   │   └── util/             # 工具类
│   ├── src/main/resources/
│   │   ├── mapper/           # MyBatis XML 映射文件
│   │   └── sql/              # 数据库 SQL 脚本
│   ├── scripts/matlab/       # MATLAB 数据处理脚本
│   │   ├── eeg/              # 脑电处理算法
│   │   ├── ecg/              # 心电处理算法
│   │   └── behavior/         # 行为数据处理算法
│   ├── uploads/              # 文件上传目录
│   ├── results/              # 结果文件目录
│   └── pom.xml               # Maven 依赖配置
├── frontend/                 # Vue 3 前端项目
│   ├── src/
│   │   ├── api/              # API 接口封装
│   │   ├── assets/           # 静态资源
│   │   ├── components/       # 公共组件
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # Pinia 状态管理
│   │   ├── utils/            # 工具函数
│   │   └── views/            # 页面组件
│   │       ├── upload/       # 数据上传模块
│   │       ├── process/      # 数据处理模块
│   │       ├── result/       # 结果查看模块
│   │       ├── management/   # 数据管理模块
│   │       └── system/       # 系统管理模块
│   ├── .env.development      # 开发环境配置
│   ├── .env.production       # 生产环境配置
│   ├── .env.test             # 测试环境配置
│   ├── vite.config.js        # Vite 配置
│   └── package.json
├── .gitignore                # Git 忽略文件
└── README.md                 # 项目说明文档
```

## 功能模块

### 1. 用户认证
- 用户登录/注册
- 忘记密码
- JWT Token 认证

### 2. 数据上传
- 脑电数据上传 (EDF/EEG/MAT 格式)
- 心电数据上传 (EDF/ECG/MAT/CSV 格式)
- 行为数据上传 (CSV/XLSX/XLS 格式)

### 3. 数据处理
- 待处理任务队列
- 处理中任务实时监控
- MATLAB 算法执行
- 处理日志查看

### 4. 结果查看
- 脑电分析结果可视化
- 心电分析结果可视化
- 行为数据分析结果
- 图表导出

### 5. 数据管理
- 原始数据管理（查看、删除）
- 结果数据管理（查看、下载、删除）
- 文件关联查询

### 6. 系统管理
- 系统日志查看
- 操作记录追踪

## 快速开始

### 环境要求

- **前端**: Node.js >= 16.0.0, npm >= 8.0.0
- **后端**: JDK 8+, Maven 3.6+
- **数据库**: MySQL 8.0+
- **MATLAB**: R2019b+ (用于数据处理算法执行)

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE eeg_ecg_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 执行 SQL 脚本
USE eeg_ecg_platform;
SOURCE backend/src/main/resources/sql/user.sql;
SOURCE backend/src/main/resources/sql/upload_file.sql;
SOURCE backend/src/main/resources/sql/result_file.sql;
SOURCE backend/src/main/resources/sql/process_task.sql;
SOURCE backend/src/main/resources/sql/process_log.sql;
```

### 2. 后端启动

```bash
cd backend

# 修改数据库配置 (src/main/resources/application.yml)
# 配置 MySQL 连接信息

# 构建项目
mvn clean package -DskipTests

# 启动应用
java -jar target/backend-1.0.0.jar
# 或使用 IDE 直接运行 Application.java
```

后端启动地址：`http://localhost:8080`

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发环境运行
npm run dev

# 生产环境构建
npm run build
```

前端启动地址：`http://localhost:5173`

### 测试账号

开发环境提供模拟登录功能：
- **账号**: `admin`
- **密码**: `123456`

## 环境配置

### 前端环境变量

| 变量名 | 说明 | 开发环境 | 生产环境 |
|--------|------|----------|----------|
| `VITE_APP_TITLE` | 应用标题 | EEG-ECG Platform | EEG-ECG Platform (生产环境) |
| `VITE_API_BASE_URL` | API 基础路径 | `/api` | `/api` |
| `VITE_APP_ENV` | 环境标识 | `development` | `production` |
| `VITE_DEBUG` | 调试模式 | `true` | `false` |
| `VITE_IMG_BASE_URL` | 图片基础路径 | `/api/results` | `/api/upload` |

### 后端配置文件

位置：`backend/src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/eeg_ecg_platform?useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password

  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB

  # MATLAB 引擎配置
  matlab:
    matlab-root: /path/to/matlab
```

### 代理配置

前端开发服务器配置了代理，将 `/api` 请求转发到后端：

```javascript
// vite.config.js
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

## API 接口

### 用户认证
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/user/login` | 用户登录 |
| POST | `/api/user/register` | 用户注册 |
| POST | `/api/user/forgot-password` | 忘记密码 |
| POST | `/api/user/logout` | 用户登出 |
| GET | `/api/user/info` | 获取用户信息 |

### 文件上传
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/upload/eeg` | 上传脑电数据 |
| POST | `/api/upload/ecg` | 上传心电数据 |
| POST | `/api/upload/behavior` | 上传行为数据 |

### 数据处理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/process/pending` | 获取待处理任务 |
| GET | `/api/process/running` | 获取处理中任务 |
| GET | `/api/process/logs` | 获取处理日志 |
| POST | `/api/process/start` | 开始处理任务 |

### 结果查询
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/result/eeg` | 查询脑电结果 |
| GET | `/api/result/ecg` | 查询心电结果 |
| GET | `/api/result/behavior` | 查询行为结果 |

### 数据管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/management/original` | 查询原始数据列表 |
| DELETE | `/api/management/original/{id}` | 删除原始数据 |
| GET | `/api/management/result` | 查询结果数据列表 |
| DELETE | `/api/management/result/{id}` | 删除结果数据 |

## 路由模式

项目默认使用 **Hash 模式**路由：
- URL 格式：`http://localhost:5173/#/upload/eeg`
- 优点：部署简单，不需要服务器配置

如需切换到 History 模式：
1. 修改 `frontend/src/router/index.js`，将 `createWebHashHistory()` 改为 `createWebHistory()`
2. 配置服务器重定向所有路由到 `index.html`

## 项目特点

1. **前后端分离**: Spring Boot + Vue 3，分层清晰
2. **环境分离**: 开发/测试/生产环境独立配置
3. **代理配置**: 前端配置代理解决跨域问题
4. **模块化设计**: 按功能划分模块，便于维护和扩展
5. **路由守卫**: 全局路由守卫验证用户登录状态
6. **请求拦截**: 统一处理 Token 认证和错误响应
7. **MATLAB 集成**: 后端调用 MATLAB Engine 执行专业数据处理算法

## 注意事项

1. **环境变量**: 前端环境变量必须以 `VITE_` 开头才能在客户端代码中访问
2. **文件上传**: 默认限制 100MB，可通过 `application.yml` 调整
3. **MATLAB 依赖**: 数据处理功能需要服务器安装 MATLAB 及对应工具箱
4. **跨域**: 开发环境通过 Vite 代理解决，生产环境建议使用 Nginx 反向代理

## 开发团队

© 2026 研究生毕业设计

## 许可证

MIT License
