<p align="center">
  <h1 align="center">🏠 DormDrop</h1>
  <p align="center">校园宿舍电商平台 — 基于 Spring Boot + Vue 3 的电商应用</p>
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

DormDrop 是一个面向校园宿舍场景的电商平台，支持用户浏览商品、下单购买、商家入驻管理等功能，并集成了 AI 智能对话助手。项目采用前后端分离架构，包含用户端和管理后台，后端统一由 DormDrop 提供服务，前端统一在 DromDropClient 中构建。

> 本项目为 Spring 框架课程结课作业。

## 🏗️ 项目结构

```
DormDrop/
├── DromDropClient/          # 前端（Vue 3 + Vite）
│   ├── src/
│   │   ├── views/           # 页面组件（用户端 + admin/ 管理后台）
│   │   ├── components/      # 公共组件
│   │   ├── api/             # 接口封装（admin.js 为后台管理接口）
│   │   ├── utils/           # 工具函数
│   │   └── router/          # 路由配置
│   └── package.json
└── DormDrop/                # 后端服务（Spring Boot）
    ├── src/main/java/com/juntroy/dormdrop/
    │   ├── controller/      # API 控制器（含 Admin* 后台管理接口）
    │   ├── service/         # 业务逻辑层
    │   ├── mapper/          # 数据访问层
    │   ├── domain/          # 实体类
    │   ├── request/         # 请求参数与 VO
    │   ├── ai/              # AI 模块
    │   ├── common/          # 通用响应、异常码、配置
    │   └── util/            # 工具类
    └── pom.xml
```

## ✨ 功能模块

### 用户端（DromDropClient，路径 `/home`）

| 模块 | 功能 |
|------|------|
| 👤 用户管理 | 注册、登录、个人信息编辑、密码修改 |
| 🛍️ 商品浏览 | 商品列表展示、分类筛选、商品详情 |
| ❤️ 商品收藏 | 商品详情页收藏/取消收藏、我的收藏列表 |
| 🎯 商品推荐 | 首页基于协同过滤（下单、收藏、搜索记录）生成个性化推荐 |
| 🔄 以物换物 | 商品可填写换物备注（如“可用XXX交换”），通过聊天框发送文字/图片协商交换 |
| 🔨 拍卖专区 | 商家发布拍卖（起拍价/最低加价/预估价/截止时间），用户出价竞拍；到期自动为最高出价人生成待付款订单，达到预估价商家可提前截止 |
| ⭐ 商家详情与评价 | 商品页点击商家头像进入商家详情页，查看在售商品与商家评分；订单完成后买家可评价，商品详情展示评价与评分 |
| 💬 买卖家聊天 | 商品详情/订单发起聊天，支持文字与图片消息，我的消息列表 |
| 📷 送达拍照 | 商家送达时可拍照上传，照片自动发送到聊天框 |
| 🔍 失物招领 | 商家与普通用户发布失物招领/寻物求助，支持拍照上传图片、评论和联系方式展示 |
| 📦 订单系统 | 下单购买、订单查看、订单状态跟踪 |
| 🏪 商家功能 | 商家申请入驻、商品上架/管理、订单处理 |
| 🤖 AI 助手 | 多模型 AI 对话（支持 Qwen、DeepSeek、Kimi 等）|

### 管理后台（DromDropClient，路径 `/admin/login`）

后台已从若依框架重构并融合进主后端与前端，使用系统 `user` 表中 `userRole = 0` 的账号登录：

| 模块 | 功能 |
|------|------|
| 📊 数据概览 | 客户、商品、待处理申请、订单数量统计 |
| 🛒 商品管理 | 商品分页查询、新增、修改、批量删除、导出 |
| 📝 商品申请 | 商品申请列表、详情查看、审核通过/拒绝、导出 |
| 🏪 商家申请 | 商家申请列表、审核通过（自动升级为商家角色）/拒绝、导出 |
| 👥 客户管理 | 客户分页查询、新增、修改、批量删除、导出 |

> 后台管理说明：产品审核通过后会自动写入 `goods` 表；商家申请通过后会将对应用户的 `userRole` 更新为 `2`（商家）。

## 🛠️ 技术栈

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5 | 渐进式 JavaScript 框架 |
| Vite | 6.0 | 前端构建工具 |
| Vant | 4.9 | 移动端 UI 组件库（用户端） |
| Element Plus | 2.x | 后台管理 UI 组件库 |
| Vue Router | 4.6 | 前端路由 |

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.4.11 | 主框架 |
| MyBatis-Plus | 3.5.14 | ORM 框架 |
| Spring AI | 1.0.1 | AI 集成框架 |
| Apache POI | 5.4.1 | 后台数据导出 |
| MySQL | 8.0 | 关系型数据库 |
| Session | — | 用户与管理员认证 |

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Maven** 3.6+
- **Node.js** 18+
- **MySQL** 8.0+

### 1. 数据库初始化

全新部署可直接执行完整初始化脚本（已包含建库、全部业务表与字段以及可选初始化数据，无需再执行 `V2` ~ `V6`）：

```bash
mysql -u root -p < sql/V1_dormdrop_init.sql
```

如果数据库已经存在旧业务表，按顺序执行缺失的增量脚本即可：

```bash
mysql -u root -p dormdrop < sql/V2_favorite_search.sql
mysql -u root -p dormdrop < sql/V3_chat.sql
mysql -u root -p dormdrop < sql/V4_lostfound.sql
mysql -u root -p dormdrop < sql/V5_exchange.sql
mysql -u root -p dormdrop < sql/V6_auction.sql
mysql -u root -p dormdrop < sql/V7_review.sql
```

完整脚本内附可选的测试账号（首次创建数据时会插入）：

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `admin123` | 管理员（`userRole = 0`） |
| `merchant` | `12345678` | 商家（`userRole = 2`） |
| `user1` | `12345678` | 普通用户（`userRole = 1`） |

同时初始化了商品分类和用于注册校验的示例学号（`2025001` ~ `2025003`）。

### 2. 启动后端服务

```bash
cd DormDrop

# 配置数据库连接（环境变量）
export DB_USERNAME=root
export DB_PASSWORD=your_password
export API_KEY=your_dashscope_api_key   # AI 功能需要阿里云 DashScope API Key

mvn spring-boot:run
# 服务运行在 http://localhost:80
```

### 3. 启动前端

```bash
cd DromDropClient

npm install
npm run dev
# 用户端访问 http://localhost:5173
# 管理后台访问 http://localhost:5173/admin/login
```

## ⚙️ 配置说明

项目中的敏感配置已通过环境变量方式管理，启动前请设置以下环境变量：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | — |
| `API_KEY` | 阿里云 DashScope API Key | — |

## 📸 页面展示

### 用户端页面

- **首页** — 商品浏览与搜索
- **订单** — 订单列表与管理
- **AI 对话** — 智能助手聊天
- **个人中心** — 用户信息与设置

### 管理后台

- **数据概览** — 平台数据统计
- **商品管理** — 商品增删改查与导出
- **商品申请 / 商家申请** — 入驻与上架审核
- **客户管理** — 客户信息维护

## 📝 License

本项目仅供学习交流使用。

## 👤 作者

- **JunTroy** — [1437743263@qq.com](mailto:1437743263@qq.com)

---

<p align="center">
  <sub>Made with ❤️ for Spring Course Final Project</sub>
</p>
