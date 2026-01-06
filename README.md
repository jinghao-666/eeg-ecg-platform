# EEG-ECG 数据处理平台

一个基于 Vue 3 + Vite 构建的脑电/心电数据处理平台，用于实验室数据管理、上传、处理和结果查看。

## 技术栈

- **前端框架**: Vue 3.5.24
- **构建工具**: Vite 7.2.4
- **UI 组件库**: Element Plus 2.13.0
- **状态管理**: Pinia 3.0.4
- **路由管理**: Vue Router 4.6.4
- **数据可视化**: ECharts 6.0.0
- **HTTP 客户端**: Axios 1.13.2

## 项目结构

```
eeg-ecg-platform/
├── src/
│   ├── api/              # API 接口封装
│   │   ├── index.js      # Axios 实例配置
│   │   ├── user.js       # 用户相关 API
│   │   ├── upload.js     # 文件上传 API
│   │   ├── process.js    # 数据处理 API
│   │   └── result.js     # 结果查询 API
│   ├── assets/           # 静态资源
│   │   └── css/          # 全局样式
│   ├── components/       # 公共组件
│   │   ├── Header.vue    # 顶部导航栏
│   │   ├── Sidebar.vue   # 侧边菜单
│   │   └── UploadFile.vue # 文件上传组件
│   ├── router/           # 路由配置
│   │   └── index.js      # 路由定义
│   ├── stores/           # Pinia 状态管理
│   │   └── user.js       # 用户状态
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页面
│   │   ├── Register.vue  # 注册页面
│   │   ├── ForgotPassword.vue # 忘记密码
│   │   ├── Dashboard.vue # 仪表板
│   │   ├── NotFound.vue  # 404 页面
│   │   ├── upload/       # 数据上传模块
│   │   │   ├── UploadEeg.vue      # 脑电数据上传
│   │   │   ├── UploadEcg.vue      # 心电数据上传
│   │   │   └── UploadBehavior.vue # 行为数据上传
│   │   ├── process/      # 数据处理模块
│   │   │   ├── ProcessPending.vue # 待处理任务
│   │   │   ├── ProcessRunning.vue # 处理中任务
│   │   │   └── ProcessLogs.vue    # 处理日志
│   │   ├── result/       # 结果查看模块
│   │   │   ├── ResultEeg.vue      # 脑电结果
│   │   │   ├── ResultEcg.vue      # 心电结果
│   │   │   └── ResultBehavior.vue # 行为结果
│   │   ├── management/   # 数据管理模块
│   │   │   ├── ManagementOriginal.vue # 原始数据管理
│   │   │   └── ManagementResult.vue   # 结果数据管理
│   │   └── system/       # 系统管理模块
│   │       └── SystemLogs.vue # 系统日志
│   ├── App.vue           # 根组件
│   └── main.js           # 应用入口
├── public/               # 公共静态资源
│   └── eeg-ecg-icon.svg  # 平台图标
├── .env.development      # 开发环境配置
├── .gitignore            # Git 忽略文件配置
├── index.html            # HTML 模板
├── package.json          # 项目依赖配置
├── vite.config.js        # Vite 配置文件
└── README.md             # 项目说明文档
```

## 功能模块

### 1. 用户认证
- 登录/注册
- 忘记密码
- Token 认证

### 2. 数据上传
- 脑电数据上传 (EDF/EEG/MAT 格式)
- 心电数据上传 (EDF/ECG/MAT/CSV 格式)
- 行为数据上传 (CSV/XLSX/XLS 格式)

### 3. 数据处理
- 待处理任务队列
- 处理中任务监控
- 处理日志查看

### 4. 结果查看
- 脑电分析结果
- 心电分析结果
- 行为数据分析结果
- 数据可视化图表

### 5. 数据管理
- 原始数据管理
- 结果数据管理
- 文件删除与重新处理

### 6. 系统管理
- 系统日志查看
- 操作记录追踪

## 开始使用

### 环境要求

- Node.js >= 16.0.0
- npm >= 8.0.0 或 yarn >= 1.22.0

### 安装依赖

```bash
npm install
# 或
yarn install
```

### 开发环境运行

```bash
npm run dev
# 或
yarn dev
```

应用将在 `http://localhost:5173` 启动

### 测试账号

开发环境提供模拟登录功能：
- 账号：`admin`
- 密码：`123456`

### 构建生产版本

```bash
npm run build
# 或
yarn build
```

构建输出将生成在 `dist/` 目录

### 预览生产构建

```bash
npm run preview
# 或
yarn preview
```

## 环境配置

### 开发环境 (.env.development)

```env
VITE_APP_TITLE=EEG-ECG Platform
VITE_API_BASE_URL=/api
VITE_APP_ENV=development
```

- `VITE_APP_TITLE`: 应用标题
- `VITE_API_BASE_URL`: API 基础路径（通过 Vite 代理转发到后端）
- `VITE_APP_ENV`: 环境标识

### 代理配置

前端开发服务器配置了代理，将 `/api` 请求转发到 `http://localhost:3000`，避免跨域问题。

配置位置：`vite.config.js`

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:3000',
    changeOrigin: true,
    rewrite: (path) => path.replace(/^\/api/, '')
  }
}
```

## 后端接口要求

后端服务需要实现以下 API 接口：

### 用户认证
- `POST /user/login` - 用户登录
- `POST /user/register` - 用户注册
- `POST /user/forgot-password` - 忘记密码
- `POST /user/logout` - 用户登出
- `GET /user/info` - 获取用户信息

### 文件上传
- `POST /upload/eeg` - 上传脑电数据
- `POST /upload/ecg` - 上传心电数据
- `POST /upload/behavior` - 上传行为数据

### 数据处理
- `GET /process/pending` - 获取待处理任务
- `GET /process/running` - 获取处理中任务
- `GET /process/logs` - 获取处理日志
- `POST /process/start` - 开始处理任务

### 结果查询
- `GET /result/eeg` - 查询脑电结果
- `GET /result/ecg` - 查询心电结果
- `GET /result/behavior` - 查询行为结果

## 路由模式

项目默认使用 Hash 模式路由：
- URL 格式：`http://localhost:5173/#/upload/eeg`
- 优点：部署简单，不需要服务器配置

如需切换到 History 模式：
1. 修改 `src/router/index.js`，将 `createWebHashHistory()` 改为 `createWebHistory()`
2. 配置服务器重定向所有路由到 `index.html`

## 项目特点

1. **环境分离**：开发环境使用模拟登录，生产环境使用真实 API
2. **代理配置**：前端配置代理解决跨域问题，无需后端配置 CORS
3. **模块化设计**：按功能划分模块，便于维护和扩展
4. **路由守卫**：全局路由守卫验证用户登录状态
5. **请求拦截**：统一处理 Token 认证和错误响应

## 注意事项

1. 开发环境使用模拟登录功能，实际部署时需连接真实后端 API
2. 环境变量必须以 `VITE_` 开头才能在客户端代码中访问
3. 文件上传限制为 100MB，可根据实际需求调整
4. 后端服务需要运行在 `http://localhost:3000`，或修改代理配置

## 开发团队

© 2026 研究生毕业设计

## 许可证

MIT License
