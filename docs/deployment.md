# 部署说明

## 本地开发

准备环境：

- Docker
- Docker Compose
- JDK 21
- 可选：Gradle

创建环境变量文件：

```bash
cp .env.example .env
```

修改 `.env` 中的：

- `JWT_SECRET`
- PostgreSQL 密码
- MinIO 密码
- 后续 AI 和地图 Key

启动：

```bash
docker compose up --build
```

访问：

- 后端：`http://localhost:8080`
- PostgreSQL：`localhost:5432`
- MinIO API：`http://localhost:9100`
- MinIO Console：`http://localhost:9101`

## 数据库初始化

Phase 1 后端启动时自动创建：

- `users`
- `couples`
- `couple_invites`

后续引入 Flyway 后，初始化命令会改为执行 migration。

## 后端本机运行

如果安装了 Gradle：

```bash
cd server
export JWT_SECRET=replace-with-a-long-random-secret-at-least-32-chars
export DATABASE_URL=jdbc:postgresql://localhost:5432/dogdog_diary
export DATABASE_USER=dogdog
export DATABASE_PASSWORD=dogdog_dev_password
gradle run
```

## 生产部署建议

- 使用云服务器或容器平台运行 Ktor 服务。
- PostgreSQL 使用云数据库或独立容器卷。
- MinIO 可替换为阿里云 OSS、腾讯云 COS 或其他 S3 兼容服务。
- 使用 Nginx/Caddy 做 HTTPS 反向代理。
- 只暴露后端 HTTPS 端口，不暴露 PostgreSQL 和 MinIO 内网端口。
- `.env` 不提交 Git，由服务器本地文件或 Secret Manager 注入。

## 高德地图 Key

Android 高德地图 Key 配置建议：

1. 在高德开放平台创建 Android Key。
2. 绑定 Android 包名 `com.dogdogdiary.app` 和签名 SHA1。
3. 本地开发把 Key 放入 Android 项目的 `local.properties`：

```properties
AMAP_ANDROID_KEY=your-key
```

4. Gradle 读取并写入 Manifest placeholder。
5. 不要把真实 Key 写入仓库。

## Gitee 模力方舟

后端 `.env`：

```text
GITEE_AI_TOKEN=your-token
GITEE_AI_BASE_URL=https://ai.gitee.com
```

Android 只调用后端 `/api/ai/chat`，不持有 token。

## 常用命令

查看日志：

```bash
docker compose logs -f server
```

停止：

```bash
docker compose down
```

清空本地数据：

```bash
docker compose down -v
```
