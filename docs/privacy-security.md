# 隐私与安全

## 密钥管理

禁止提交真实密钥。以下值只能放在 `.env`、服务器环境变量或 CI Secret：

- `JWT_SECRET`
- `DATABASE_PASSWORD`
- `MINIO_ROOT_PASSWORD`
- `S3_SECRET_KEY`
- `GITEE_AI_TOKEN`
- 高德地图正式 Key

仓库只保留 `.env.example` 占位。

## JWT

- 注册和登录返回 JWT。
- JWT subject 为用户 UUID。
- 所有业务接口必须校验 JWT。
- 生产环境必须使用足够长且随机的 `JWT_SECRET`。
- Android 使用 DataStore 保存 token，后续可配合 App Lock 和系统生物识别。

## 密码

- 后端使用 BCrypt 保存密码哈希。
- 不记录明文密码。
- 登录错误统一返回 `INVALID_CREDENTIALS`，避免枚举邮箱状态。

## Couple 权限模型

- 一个用户只能属于一个 couple。
- 一个 couple 最多两个用户。
- 所有共享数据必须带 `coupleId`。
- 所有私密数据必须带 `ownerUserId`。

查询共享/私密内容时，后端必须过滤：

```text
same couple
AND (shared OR owner is current user)
```

## 生理期数据

- 默认 `PRIVATE`。
- 仅 owner 可见，除非主动设置为共享。
- 页面必须显示：预测仅用于生活记录，不作为医学诊断或避孕依据。

## AI 安全

- Android 端不得直接调用 Gitee 模力方舟。
- `GITEE_AI_TOKEN` 只存在后端环境变量中。
- `/api/ai/chat` 需要 JWT。
- 私密 AI 对话只允许创建者读取。
- 共享 AI 对话只允许同一 couple 双方读取。
- 后续应增加敏感内容最小化策略：只传必要上下文给 AI。

## 图片和对象存储

- 图片上传通过后端签名 URL 或后端代理。
- `photo_assets` 记录 owner、couple、visibility。
- 下载图片也需要权限校验，不能仅靠对象存储公开 URL。

## Android 权限

- 定位权限：只在地图打卡/POI 附近搜索时申请，并解释用途。
- 图片选择：优先使用 Android Photo Picker。
- 后续可加 App Lock：PIN 或系统生物识别。

## 生产建议

- 后端只通过 HTTPS 暴露。
- 数据库和 MinIO 不直接暴露公网。
- JWT secret 定期轮换方案。
- 数据库定期备份。
- 增加审计日志：登录、绑定、删除、导出。
