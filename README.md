<p align="center">
  <h1 align="center">🏠 DormDrop</h1>
  <p align="center">校园宿舍电商平台 — 基于 Spring Boot + Vue 3 的移动端电商应用</p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.4.11-brightgreen" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Vue-3.5-blue" alt="Vue 3" />
  <img src="https://img.shields.io/badge/Vite-6.0-purple" alt="Vite" />
  <img src="https://img.shields.io/badge/Java-17-orange" alt="Java 17" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue" alt="MySQL" />
  <img src="https://img.shields.io/badge/license-MIT-green" alt="License" />
</p>

## 📖 项目简介

DormDrop 是一个面向校园宿舍场景的电商平台，支持用户浏览商品、下单购买、商家入驻管理等功能，并集成了 AI 智能对话助手。项目采用前后端分离架构，包含用户端、商家端和管理后台三个子系统。

> 本项目为 Spring 框架课程结课作业。

## 🏗️ 项目结构

```
DormDrop/
├── DromDropClient/          # 用户端前端（Vue 3 + Vite）
│   ├── src/
│   │   ├── views/           # 页面组件
│   │   ├── components/      # 公共组件
│   │   └── router/          # 路由配置
│   └── package.json
├── DormDrop/                # 主后端服务（Spring Boot）
│   ├── src/main/java/com/juntroy/dormdrop/
│   │   ├── controller/      # API 控制器
│   │   ├── service/         # 业务逻辑层
│   │   ├── mapper/          # 数据访问层
│   │   ├── domain/          # 实体类
│   │   ├── ai/              # AI 模块
│   │   └── util/            # 工具类
│   └── pom.xml
└── DormDropManage/          # 管理后台（RuoYi 框架）
    ├── ruoyi-admin/         # 管理端主模块
    ├── ruoyi-system/        # 系统模块
    ├── ruoyi-framework/     # 框架模块
    ├── ruoyi-common/        # 通用模块
    ├── ruoyi-quartz/        # 定时任务模块
    ├── ruoyi-generator/     # 代码生成模块
    ├── ruoyi-ui/            # 管理端前端（Vue + Element UI）
    └── sql/                 # 数据库脚本
```

## ✨ 功能模块

### 用户端（DromDropClient）

| 模块 | 功能 |
|------|------|
| 👤 用户管理 | 注册、登录、个人信息编辑、密码修改 |
| 🛍️ 商品浏览 | 商品列表展示、分类筛选、商品详情 |
| 📦 订单系统 | 下单购买、订单查看、订单状态跟踪 |
| 🏪 商家功能 | 商家申请入驻、商品上架/管理、订单处理 |
| 🤖 AI 助手 | 多模型 AI 对话（支持 Qwen、DeepSeek、Kimi 等）|

### 管理后台（DormDropManage）

基于 [RuoYi](https://gitee.com/y_project/RuoYi-Vue) 框架，提供完整的后台管理功能：
- 用户管理、角色管理、菜单管理
- 数据字典、参数配置
- 操作日志、登录日志
- 定时任务、代码生成
- 服务监控、缓存监控

## 🛠️ 技术栈

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5 | 渐进式 JavaScript 框架 |
| Vite | 6.0 | 前端构建工具 |
| Vant | 4.9 | 移动端 UI 组件库 |
| Vue Router | 4.6 | 前端路由 |

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.4.11 | 主框架 |
| MyBatis-Plus | 3.5.14 | ORM 框架 |
| Spring AI | 1.0.1 | AI 集成框架 |
| MySQL | 8.0 | 关系型数据库 |
| Sa-Token / JWT | — | 用户认证与授权 |

### 管理后台

| 技术 | 版本 | 说明 |
|------|------|------|
| RuoYi-Vue | 3.9.0 | 快速开发框架 |
| Spring Boot | 3.5.4 | 主框架 |
| MyBatis | 3.0.4 | ORM 框架 |
| Druid | 1.2.23 | 数据库连接池 |
| SpringDoc | 2.8.9 | API 文档 |

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Maven** 3.6+
- **Node.js** 18+
- **MySQL** 8.0+

### 1. 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE dormdrop CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"

# 导入管理后台 SQL
mysql -u root -p dormdrop < DormDropManage/sql/ry_20250522.sql
```

### 2. 启动主后端服务

```bash
cd DormDrop

# 配置数据库连接（环境变量）
export DB_USERNAME=root
export DB_PASSWORD=your_password
export API_KEY=your_dashscope_api_key   # AI 功能需要阿里云 DashScope API Key

mvn spring-boot:run
# 服务运行在 http://localhost:80
```

### 3. 启动管理后台

```bash
cd DormDropManage

# 配置
export DB_USERNAME=root
export DB_PASSWORD=your_password
export TOKEN_SECRET=your_random_secret_key

mvn spring-boot:run
# 服务运行在 http://localhost:8080
```

### 4. 启动用户端前端

```bash
cd DromDropClient

npm install
npm run dev
# 访问 http://localhost:5173
```

## ⚙️ 配置说明

项目中的敏感配置已通过环境变量方式管理，启动前请设置以下环境变量：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | — |
| `API_KEY` | 阿里云 DashScope API Key | — |
| `TOKEN_SECRET` | JWT 令牌密钥 | — |
| `UPLOAD_PATH` | 文件上传路径 | `./uploadPath` |

## 📸 页面展示

### 用户端页面

- **首页** — 商品浏览与搜索
- **订单** — 订单列表与管理
- **AI 对话** — 智能助手聊天
- **个人中心** — 用户信息与设置

### 管理后台

- 基于 RuoYi 框架的完整后台管理系统

## 📝 License

本项目仅供学习交流使用。

- 用户端前端 (`DromDropClient/`) 和后端 (`DormDrop/`) 为原创代码
- 管理后台 (`DormDropManage/`) 基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 框架，遵循其原始许可协议

## 👤 作者

- **JunTroy** — [1437743263@qq.com](mailto:1437743263@qq.com)

---

<p align="center">
  <sub>Made with ❤️ for Spring Course Final Project</sub>
</p>
