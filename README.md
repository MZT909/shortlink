# 短链服务（ShortLink）

基于开源项目 haotangyuan/shortlink 的后端学习实践，使用 Spring Boot 3 + Redis + MySQL 实现一个高性能短链接服务。

> 说明：本项目为个人学习实践，参考 haotangyuan/shortlink 开源项目完成，重点学习 Redis 在短链系统中的典型用法。

## 技术栈

- 后端：Spring Boot 3、MyBatis-Plus
- 数据库：MySQL
- 缓存：Redis、Caffeine（本地缓存）
- 算法 / 组件：Base62 编码、布隆过滤器、Redis Lua 脚本、Redis Stream

## 核心功能

- 短链接生成：将长链接转换为短链接
- 短链跳转：访问短链返回 302 重定向到原始链接
- 访问统计：异步记录访问日志，统计 PV / UV 等指标
- 权限控制：使用 API Token 控制接口调用权限

## 实现要点

- 短码生成：使用 Redis 号段模式配合 Base62 编码生成唯一短码，避免数据库自增 ID 直接暴露
- 多级缓存：构建 Caffeine → Redis → 布隆过滤器的查询链路，减少数据库访问并防止缓存穿透
- 限流：使用 Redis Lua 脚本实现滑动窗口限流，保证限流操作的原子性
- 异步统计：通过 Redis Stream 异步消费访问日志，统计 PV / UV

## 本地运行

1. 克隆仓库

   ```bash
   git clone https://github.com/MZT909/shortlink.git
   cd shortlink
   ```

2. 导入数据库 SQL，启动 MySQL 与 Redis

3. 修改 `application.yml` 中的数据库和 Redis 配置

4. 启动项目

   ```bash
   mvn spring-boot:run
   ```

## 学习收获

- 掌握 Redis 号段模式、Lua 脚本、Stream 等常用能力
- 理解缓存穿透、缓存一致性与多级缓存的常见解决思路
- 熟悉 Spring Boot 3 项目结构与接口设计规范
