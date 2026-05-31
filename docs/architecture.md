# 架构设计

## 总体架构

```text
Android App
  ├─ Compose UI
  ├─ ViewModel + StateFlow
  ├─ Repository
  ├─ Retrofit/OkHttp
  ├─ Room/DataStore
  └─ 高德地图 SDK

Ktor Server
  ├─ Routing
  ├─ JWT Auth
  ├─ Service
  ├─ Repository
  ├─ PostgreSQL
  ├─ MinIO/S3
  └─ Gitee AI Proxy
```

## Monorepo

```text
android/DogDogDiary  Android 客户端，Phase 2 初始化
server               Ktor 后端
docs                 产品、架构、API、数据库、安全、部署文档
docker-compose.yml   本地 PostgreSQL、MinIO、后端服务
```

## Android 分层计划

- `ui`：Compose 页面、导航、主题。
- `viewmodel`：页面状态、事件处理。
- `domain`：UseCase、业务模型。
- `data`：Repository、Retrofit API、Room DAO、DataStore。
- `map`：高德地图封装、POI 搜索、定位权限处理。

Android 端不保存服务端密钥，不直接调用 Gitee 模力方舟。高德地图 Key 使用 `local.properties`、Gradle BuildConfig 或 CI Secret 注入，真实 Key 不提交。

## 后端分层

- `routes`：HTTP 路由与请求响应转换。
- `service`：业务规则，例如邀请码绑定、权限判断。
- `database`：Exposed 表定义与 Repository。
- `auth`：JWT、密码哈希、邀请码生成。
- `config`：环境变量配置。

Phase 1 使用 Exposed `SchemaUtils.create` 自动建表，便于本地快速启动。Phase 2 或 Phase 3 开始引入 Flyway 管理数据库迁移。

## 认证流程

1. 用户注册或登录。
2. 后端返回 JWT。
3. Android 将 JWT 存入 DataStore。
4. Retrofit 拦截器给 API 添加 `Authorization: Bearer <token>`。
5. 后端所有 `/api/*` 业务接口校验 JWT。

## 情侣绑定流程

1. 用户 A 注册/登录。
2. 用户 A 调用 `POST /api/couple/invite`。
3. 若 A 未属于情侣关系，后端创建 `couples` 并把 A 加入。
4. 后端创建 7 天有效的邀请码。
5. 用户 B 注册/登录。
6. 用户 B 调用 `POST /api/couple/join`。
7. 后端校验邀请码未过期、未使用、情侣关系未满员、B 不属于其他 couple。

## 实时同步计划

Phase 1 不实现实时同步。后续优先方案：

- 服务端提供 `/api/sync/events` SSE。
- 共享内容创建/更新后写入事件表并推送。
- Android 订阅 SSE，增量刷新 Room 缓存。

## 对象存储计划

- 开发环境 MinIO。
- 后端签发预上传 URL 或代理上传。
- `photo_assets` 保存对象 key、缩略图 key、owner、couple、可见性和引用关系。
- 生产可替换为 S3 兼容服务。

## AI 代理计划

- Android 调用后端 `/api/ai/chat`。
- 后端读取 `GITEE_AI_TOKEN`。
- 后端保存 `ai_conversations` 与 `ai_messages`。
- 私密会话按 owner 校验，共享会话按 couple 校验。
- 支持流式优先；若 Gitee 模力方舟流式能力不稳定，先落非流式。
