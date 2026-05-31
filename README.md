# 狗狗日记

「狗狗日记」是一款给两个人长期使用的 Android 情侣日记 App。仓库采用 monorepo，包含 Android 原生客户端、Ktor 后端、部署配置和产品/架构文档。

当前进度：Phase 0 文档与 Phase 1 后端最小可运行版本。

## 目录结构

```text
dogdog-diary/
├── android/
│   └── DogDogDiary/
├── server/
├── docs/
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

## 本地启动后端

1. 准备环境：

```bash
cp .env.example .env
```

2. 按需修改 `.env`：

```text
JWT_SECRET=请改成至少 32 位随机字符串
DATABASE_PASSWORD=本地数据库密码
GITEE_AI_TOKEN=后续接入 AI 时填写
AMAP_ANDROID_KEY=后续 Android 地图接入时填写
```

3. 启动 PostgreSQL、MinIO 和 Ktor 后端：

```bash
docker compose up --build
```

服务启动后会自动连接 PostgreSQL 并创建 Phase 1 需要的三张表：`users`、`couples`、`couple_invites`。

MinIO 默认映射到宿主机 `9100/9101`，避免和本机已有服务占用 `9000` 冲突；容器内对象存储地址仍是 `http://minio:9000`。

## 测试接口

健康检查：

```bash
curl http://localhost:8080/health
```

注册：

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"password123","displayName":"我"}'
```

登录：

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"password123"}'
```

带 JWT 获取当前用户：

```bash
curl http://localhost:8080/api/me \
  -H "Authorization: Bearer <token>"
```

创建情侣邀请码：

```bash
curl -X POST http://localhost:8080/api/couple/invite \
  -H "Authorization: Bearer <token>"
```

另一台手机/另一个账号使用邀请码绑定：

```bash
curl -X POST http://localhost:8080/api/couple/join \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <partner-token>" \
  -d '{"code":"ABCD2345"}'
```

更多 request/response 示例见 [docs/api.md](docs/api.md)。

## 本地构建后端

如果本机安装了 Gradle：

```bash
cd server
gradle test
gradle build
```

如果没有本机 Gradle，可以通过 Docker 构建：

```bash
docker compose build server
```

## 环境变量与密钥

真实密钥只放在 `.env`、服务器环境变量或 CI Secret 中。不要提交：

- `JWT_SECRET`
- 数据库密码
- MinIO/S3 密钥
- `GITEE_AI_TOKEN`
- 高德地图正式 Key

## 文档

- [产品需求](docs/product-requirements.md)
- [架构设计](docs/architecture.md)
- [数据库设计](docs/database-schema.md)
- [API 设计](docs/api.md)
- [隐私与安全](docs/privacy-security.md)
- [部署说明](docs/deployment.md)
