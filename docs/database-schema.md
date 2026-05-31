# 数据库设计

数据库：PostgreSQL。

时间字段统一存 UTC `timestamp`，API 以 ISO-8601 字符串返回。

## Phase 1 已实现表

### users

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| id | uuid | PK | 用户 ID |
| email | varchar(255) | unique, not null | 登录邮箱，小写存储 |
| password_hash | varchar(255) | not null | BCrypt 哈希 |
| display_name | varchar(80) | not null | 昵称 |
| avatar_url | varchar(1024) | nullable | 头像 URL |
| couple_id | uuid | FK couples.id, nullable | 所属情侣关系 |
| created_at | timestamp | not null | 创建时间 |
| updated_at | timestamp | not null | 更新时间 |

### couples

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| id | uuid | PK | 情侣关系 ID |
| created_by_user_id | uuid | not null | 创建者 |
| created_at | timestamp | not null | 创建时间 |
| updated_at | timestamp | not null | 更新时间 |

规则：一个 couple 最多两个 users。当前通过服务层校验，后续可增加数据库约束或触发器。

### couple_invites

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| id | uuid | PK | 邀请 ID |
| couple_id | uuid | FK couples.id | 邀请所属 couple |
| code | varchar(16) | unique, not null | 邀请码 |
| created_by_user_id | uuid | FK users.id | 创建者 |
| expires_at | timestamp | not null | 过期时间 |
| used_by_user_id | uuid | FK users.id, nullable | 使用者 |
| used_at | timestamp | nullable | 使用时间 |
| created_at | timestamp | not null | 创建时间 |

## 后续核心表设计

### diary_entries

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum `PRIVATE|SHARED`
- entry_date date
- title varchar(120)
- content_markdown text
- weather varchar(80)
- tiny_moment text
- location_place_id uuid nullable
- created_at timestamp
- updated_at timestamp
- deleted_at timestamp nullable

### mood_records

- id uuid PK
- diary_entry_id uuid nullable
- couple_id uuid
- owner_user_id uuid
- visibility enum
- mood enum：开心、想念、平静、感动、委屈、焦虑、生气、疲惫、难过、甜蜜、安全感、吃醋、期待
- intensity int
- note text
- record_date date
- created_at timestamp

### period_records

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum default `PRIVATE`
- start_date date
- end_date date nullable
- flow enum `LIGHT|MEDIUM|HEAVY`
- symptoms text[]
- note text
- predicted_next_start date nullable
- predicted_ovulation_date date nullable
- predicted_fertile_start date nullable
- predicted_fertile_end date nullable
- created_at timestamp
- updated_at timestamp

### memory_notes

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum
- title varchar(160)
- content_markdown text
- memory_date date
- mood varchar(40)
- tags text[]
- place_id uuid nullable
- is_pinned boolean
- created_at timestamp
- updated_at timestamp

### anniversaries

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum
- name varchar(120)
- anniversary_date date
- type enum
- repeat_yearly boolean
- note text
- cover_photo_id uuid nullable
- created_at timestamp
- updated_at timestamp

### map_cities

- id uuid PK
- couple_id uuid
- city_code varchar(40)
- city_name varchar(80)
- visit_count int
- photo_count int
- last_visited_at timestamp nullable
- created_at timestamp
- updated_at timestamp

### map_places

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum
- category enum
- title varchar(160)
- poi_id varchar(120) nullable
- place_name varchar(160)
- city_name varchar(80)
- city_code varchar(40)
- latitude decimal
- longitude decimal
- visited_at timestamp
- mood varchar(40)
- rating int nullable
- note_markdown text
- tags text[]
- created_at timestamp
- updated_at timestamp

### photo_assets

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum
- object_key varchar(1024)
- thumbnail_object_key varchar(1024)
- mime_type varchar(120)
- size_bytes bigint
- width int nullable
- height int nullable
- created_at timestamp

### ai_conversations

- id uuid PK
- couple_id uuid
- owner_user_id uuid
- visibility enum
- title varchar(160)
- created_at timestamp
- updated_at timestamp

### ai_messages

- id uuid PK
- conversation_id uuid
- couple_id uuid
- sender_user_id uuid nullable
- role enum `USER|ASSISTANT|SYSTEM`
- content text
- mentions text[]
- created_at timestamp

## 权限过滤原则

所有业务表查询必须满足：

```sql
couple_id = :currentUserCoupleId
AND (
  visibility = 'SHARED'
  OR owner_user_id = :currentUserId
)
```

生理期、私密日记、私密记忆、私密 AI 对话必须由后端执行此过滤，不能依赖 Android 前端隐藏。
