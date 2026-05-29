# My Blog - 个人博客平台

  基于 Docker + Nginx + WordPress 的个人博客平台

  一个基于 Linux 云服务器搭建的个人博客平台项目，使用 Docker 实现容器化部署，并结合 Nginx、HTTPS、Prometheus、Grafana
  等组件完成基础运维与监控实践。

  ## 项目技术栈

  - Linux
  - Docker
  - Docker Compose
  - Nginx
  - WordPress
  - MySQL
  - HTTPS / SSL
  - Prometheus
  - Grafana

  ## 项目内容

  - 基于 Linux 云服务器完成 Web 服务环境搭建
  - 使用 Docker Compose 编排 WordPress 与 MySQL 服务
  - 配置 Nginx 反向代理，实现域名访问
  - 完成 HTTPS 配置，实现 SSL 安全访问
  - 搭建 Prometheus + Grafana 监控系统
  - 实现服务器资源可视化监控
  - 使用 Docker、Nginx 与 Linux 日志进行问题排查

  ## 项目中解决的问题

  - HTTPS 403 认证失败问题
  - Nginx 反向代理配置异常
  - Docker 容器启动失败问题
  - 容器端口冲突问题
  - 域名解析与 SSL 配置问题
  - 云服务器资源与服务排查问题

  ## 项目目标

  通过该项目学习并实践：

  - Linux 基础运维
  - Docker 容器化部署
  - Web 服务架构
  - Nginx 反向代理
  - HTTPS 配置
  - 监控系统搭建
  - 云原生运维基础能力

  ## 快速开始

  ### 前置条件

  - 已安装 Docker
  - 已安装 Docker Compose

  ### 启动项目

  ```bash
  # 克隆项目
  git clone https://github.com/BellWinter/my-blog.git
  cd my-blog

  # 启动服务
  docker-compose up -d

  访问

  - WordPress: http://你的服务器IP
  - Grafana: http://你的服务器IP:3000

  项目结构

  .
  ├── docker-compose.yml    # Docker Compose 编排文件
  └── README.md             # 项目说明文档

  作者

  Bellwinter
  - GitHub: @BellWinter (https://github.com/BellWinter)
