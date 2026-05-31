# API 设计

基础地址：`http://localhost:8080`

统一响应：

```json
{
  "success": true,
  "data": {}
}
```

错误响应：

```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Readable message."
  }
}
```

需要登录的接口使用：

```http
Authorization: Bearer <jwt>
```

## GET /health

健康检查。

Request：

```bash
curl http://localhost:8080/health
```

Response 200：

```json
{
  "success": true,
  "data": {
    "status": "ok",
    "service": "dogdog-diary-server"
  }
}
```

## POST /api/auth/register

注册用户。

Request：

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"password123","displayName":"我"}'
```

Body：

```json
{
  "email": "me@example.com",
  "password": "password123",
  "displayName": "我"
}
```

Response 201：

```json
{
  "success": true,
  "data": {
    "token": "jwt-token",
    "user": {
      "id": "b6fd7a06-6d53-4938-bd4d-bde1c3a54b68",
      "email": "me@example.com",
      "displayName": "我",
      "coupleId": null,
      "createdAt": "2026-05-31T12:00:00Z"
    }
  }
}
```

可能错误：

- `INVALID_EMAIL`
- `WEAK_PASSWORD`
- `INVALID_DISPLAY_NAME`
- `EMAIL_ALREADY_EXISTS`

## POST /api/auth/login

用户登录。

Request：

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"password123"}'
```

Body：

```json
{
  "email": "me@example.com",
  "password": "password123"
}
```

Response 200：

```json
{
  "success": true,
  "data": {
    "token": "jwt-token",
    "user": {
      "id": "b6fd7a06-6d53-4938-bd4d-bde1c3a54b68",
      "email": "me@example.com",
      "displayName": "我",
      "coupleId": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:00:00Z"
    }
  }
}
```

可能错误：

- `INVALID_EMAIL`
- `INVALID_CREDENTIALS`

## GET /api/me

获取当前用户、情侣关系和伴侣信息。

Request：

```bash
curl http://localhost:8080/api/me \
  -H "Authorization: Bearer <token>"
```

Response 200：

```json
{
  "success": true,
  "data": {
    "user": {
      "id": "b6fd7a06-6d53-4938-bd4d-bde1c3a54b68",
      "email": "me@example.com",
      "displayName": "我",
      "coupleId": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:00:00Z"
    },
    "couple": {
      "id": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:02:00Z"
    },
    "partner": {
      "id": "8cc57785-f548-4ea0-baa0-3ad5779e7b74",
      "email": "her@example.com",
      "displayName": "她",
      "coupleId": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:03:00Z"
    }
  }
}
```

未绑定情侣时 `couple` 和 `partner` 为 `null`。

可能错误：

- `UNAUTHORIZED`
- `INVALID_TOKEN`

## POST /api/couple/invite

创建情侣邀请码。若当前用户还没有 couple，后端会先创建情侣关系并把当前用户加入。

Request：

```bash
curl -X POST http://localhost:8080/api/couple/invite \
  -H "Authorization: Bearer <token>"
```

Response 201：

```json
{
  "success": true,
  "data": {
    "code": "ABCD2345",
    "coupleId": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
    "expiresAt": "2026-06-07T12:00:00Z"
  }
}
```

可能错误：

- `UNAUTHORIZED`
- `COUPLE_ALREADY_FULL`
- `COUPLE_NOT_FOUND`
- `INVITE_CODE_GENERATION_FAILED`

## POST /api/couple/join

使用邀请码绑定情侣。

Request：

```bash
curl -X POST http://localhost:8080/api/couple/join \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <partner-token>" \
  -d '{"code":"ABCD2345"}'
```

Body：

```json
{
  "code": "ABCD2345"
}
```

Response 200：

```json
{
  "success": true,
  "data": {
    "couple": {
      "id": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:02:00Z"
    },
    "partner": {
      "id": "b6fd7a06-6d53-4938-bd4d-bde1c3a54b68",
      "email": "me@example.com",
      "displayName": "我",
      "coupleId": "3f7c11a9-6b7b-43c4-81fd-f9d7e4e2c6a1",
      "createdAt": "2026-05-31T12:00:00Z"
    }
  }
}
```

可能错误：

- `INVALID_INVITE_CODE`
- `INVITE_NOT_FOUND`
- `INVITE_EXPIRED`
- `INVITE_ALREADY_USED`
- `CANNOT_JOIN_OWN_INVITE`
- `USER_ALREADY_IN_COUPLE`
- `COUPLE_ALREADY_FULL`

## 后续 API 草案

### 地图

- `GET /api/map/cities`
- `GET /api/map/places`
- `POST /api/map/places`
- `GET /api/map/places/{id}`
- `PATCH /api/map/places/{id}`
- `DELETE /api/map/places/{id}`
- `GET /api/map/poi/search?keyword=&city=`

### 日历和日记

- `GET /api/diary/month?month=2026-05`
- `POST /api/diary/entries`
- `GET /api/diary/entries/{id}`
- `PATCH /api/diary/entries/{id}`
- `DELETE /api/diary/entries/{id}`
- `POST /api/period-records`
- `GET /api/period-records`

### 记忆与纪念日

- `GET /api/memories`
- `POST /api/memories`
- `PATCH /api/memories/{id}`
- `DELETE /api/memories/{id}`
- `GET /api/anniversaries`
- `POST /api/anniversaries`

### 照片

- `POST /api/photos/upload-url`
- `POST /api/photos/complete`
- `GET /api/photos/{id}`

### AI

- `GET /api/ai/conversations`
- `POST /api/ai/conversations`
- `GET /api/ai/conversations/{id}/messages`
- `POST /api/ai/chat`

AI request 草案：

```json
{
  "conversationId": "uuid-or-null",
  "visibility": "SHARED",
  "message": "@AI 帮我们安排一个周末约会",
  "context": {
    "useRecentDiary": true,
    "useRecentPlaces": true
  }
}
```

AI token 安全规则：后端从 `GITEE_AI_TOKEN` 读取；Android 不出现该 token。
