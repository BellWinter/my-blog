# My Blog - 个人博客平台

> 从 0 到 1 独立开发的个人博客系统：Vue3 前端 + Spring Boot 后端，容器化部署在 1C2G 阿里云 ECS 上，全站 HTTPS。

线上地址：**https://bellwinter.top**

## 技术栈

| 层 | 技术 |
|----|------|
| 前端 | Vue 3 · Vite · TypeScript · Element Plus · Three.js（星空粒子）· vue-i18n |
| 后端 | Spring Boot 3 · Java 21 · MyBatis-Plus · Redis · JWT |
| 数据库 | MySQL 8 |
| 部署 | Docker Compose · Nginx · Let's Encrypt |

## 功能特性

- 🎨 **黑金主题主页**：Hero 打字机、Three.js 星空粒子、统计条、文章区、身份标签、我的热爱、星空足迹、时空留言、连接矩阵
- 👤 **访客体系**：匿名 JWT 会话（sessionStorage 生命周期）、管理员后台分离鉴权
- 📝 **文章系统**：后台管理（发布/编辑/标签/分类）、Markdown 纯文本编辑自动转 HTML、代码高亮、TOC 目录、中英双语
- ⭐ **互动功能**：词卡留言板（IP 限频防刷）、星空足迹（IP 哈希定位，每 IP 一颗星）
- 📊 **数据统计**：文章/今日访客/总访客（双表按 IP 去重）、访问趋势图
- 🔒 **安全加固**：登录防爆破（IP 封禁 + 账号锁定，Redis 计数）、安全响应头（CSP/HSTS）、Nginx 版本隐藏、SSH 密钥认证

## 架构

```
用户 → HTTPS:443 → Nginx
                      ├── /        → Vue3 静态站（SPA 回退）
                      ├── /api/    → Spring Boot 后端（8080）
                      └── /assets/ → 静态资源（30d 强缓存）
                          ↓
                  MySQL 8 + Redis 7（Docker 容器）
```

## 快速开始（本地开发）

### 1. 前端

```bash
cd blog-web
npm install
npm run dev
```

### 2. 后端

```bash
cd blog-server
# 需要 Java 21 + Maven，配置好 .env 环境变量后
mvn spring-boot:run
```

## 部署（Docker Compose）

```bash
# 1. 准备环境变量
cp .env.example .env
# 编辑 .env 填入真实数据库密码、JWT_SECRET 等

# 2. 初始化数据库（首次）
docker exec -i wordpress-mysql mysql -uroot -p < db/init.sql

# 3. 构建并启动
docker compose up -d --build
```

### 后端热更新发布

容器以 bind mount 挂载宿主机 jar，发布 = 替换 jar + 重启：

```bash
# 替换 /root/blog/blog-server.jar 后
docker restart blog-server
```

## 项目结构

```
.
├── blog-web/          # Vue3 前端（Vite + TS + Element Plus）
├── blog-server/       # Spring Boot 后端（Java 21 + MyBatis-Plus + Redis）
├── db/                # 数据库初始化 SQL
├── nginx/             # Nginx 配置模板
├── docker-compose.yml # 容器编排
├── .env.example       # 环境变量示例
└── README.md
```

## 更新日志

### 2026-08
- 登录防爆破：Redis 计数实现 IP 封禁（20 次）+ 账号锁定（5 次）
- 安全响应头：CSP / HSTS / X-Frame-Options / nosniff
- Nginx 隐藏版本号（server_tokens off）
- 全部文章归档页（时间线 + 加载更多 + 筛选）
- 站点设置后台可视化配置

### 2026-08（早期）
- 黑金主题主页上线（7 大模块 + 中英双语 + 深浅色切换）
- 匿名访客会话体系
- 文章编辑器纯文本化（textToHtml / htmlToText 往返转换）
- 缓存一致性修复（Redis 写操作 pattern 失效）

### 2026-07
- 项目启动：Nuxt3 原型 → 重构为 Vue3 + Spring Boot 架构

## 作者

BellWinter
- GitHub: [@BellWinter](https://github.com/BellWinter)
- 博客: https://bellwinter.top
