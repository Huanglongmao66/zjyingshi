# 手机追剧APP — API 接口文档

**文档版本**：V1.0  
**协议**：HTTPS / RESTful JSON  
**Base URL**：`https://api.zjyingshi.example.com/v1`

---

## 一、通用约定

### 1.1 统一返回结构

所有接口返回统一包装结构：

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Int | 业务状态码，200为成功 |
| message | String | 提示信息 |
| data | Object / Array / null | 实际业务数据 |

### 1.2 通用错误码

| 错误码 | 含义 | 说明 |
|--------|------|------|
| 200 | 成功 | 请求正常处理 |
| 400 | 请求参数错误 | 参数缺失或格式非法 |
| 401 | 未授权 | 设备标识缺失或无效 |
| 403 | 禁止访问 | 无权限访问该资源 |
| 404 | 资源不存在 | 剧集/集数/用户未找到 |
| 429 | 请求过于频繁 | 触发限流 |
| 500 | 服务器内部错误 | 服务端异常，需排查日志 |

### 1.3 请求通用规范

- **请求头**：
  - `Content-Type: application/json`
  - `X-Device-Id: {device_id}` （必填，用于用户识别）
- **分页参数**（如适用）：
  - `page`：页码，从1开始，默认1
  - `size`：每页条数，默认20，最大50
- **时间格式**：ISO 8601（`yyyy-MM-dd'T'HH:mm:ss.SSS`）

---

## 二、接口清单

### 2.1 用户模块

#### POST /user/register
用户设备注册（首次打开APP时调用）

**请求体**：
```json
{
  "deviceId": "a1b2c3d4e5f6",
  "nickname": "追剧用户"
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 10001,
    "deviceId": "a1b2c3d4e5f6",
    "nickname": "追剧用户",
    "createdAt": "2026-07-28T10:00:00.000"
  }
}
```

---

#### GET /user/config
获取用户播放配置

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "playSpeed": "1.0",
    "defaultQuality": "sd",
    "autoPlay": 1,
    "muteDefault": 0
  }
}
```

---

#### PUT /user/config
更新用户播放配置

**请求体**：
```json
{
  "playSpeed": "1.5",
  "defaultQuality": "hd",
  "autoPlay": 1,
  "muteDefault": 0
}
```

**响应**：同统一返回结构，`data` 为更新后的配置对象

---

### 2.2 首页与内容模块

#### GET /home/recommend
首页推荐聚合（热门 + 最新 + 推荐）

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "hotList": [
      {
        "seriesId": 101,
        "title": "示例热门剧",
        "coverUrl": "https://cdn.example.com/cover/101.jpg",
        "rating": 8.5,
        "totalEpisodes": 24
      }
    ],
    "newList": [ ],
    "recommendList": [ ]
  }
}
```

---

#### GET /categories
获取分类列表

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "categoryId": 1,
      "name": "电视剧",
      "sortOrder": 1
    },
    {
      "categoryId": 2,
      "name": "电影",
      "sortOrder": 2
    }
  ]
}
```

---

#### GET /series/category/{categoryId}
按分类查询剧集列表

**路径参数**：`categoryId` — 分类ID

**查询参数**：
- `page`：页码，默认1
- `size`：每页条数，默认20
- `sort`：排序方式，`newest` / `rating` / `year`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 156,
    "page": 1,
    "size": 20,
    "list": [
      {
        "seriesId": 101,
        "title": "示例剧集",
        "coverUrl": "https://cdn.example.com/cover/101.jpg",
        "region": "中国大陆",
        "year": 2025,
        "rating": 8.5,
        "totalEpisodes": 24
      }
    ]
  }
}
```

---

#### GET /series/search
剧集搜索

**查询参数**：
- `keyword`：搜索关键词（必填，最少1个字符）
- `page`：页码，默认1
- `size`：每页条数，默认20

**响应**：分页剧集列表，结构同上

---

#### GET /series/{seriesId}
剧集详情（含集数列表）

**路径参数**：`seriesId` — 剧集ID

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "seriesId": 101,
    "title": "示例剧集",
    "coverUrl": "https://cdn.example.com/cover/101.jpg",
    "description": "这是一个示例剧集简介...",
    "region": "中国大陆",
    "year": 2025,
    "rating": 8.5,
    "totalEpisodes": 24,
    "isFavorite": false,
    "episodes": [
      {
        "episodeId": 1001,
        "episodeNumber": 1,
        "title": "第一集",
        "duration": 2700,
        "videoUrl": "https://cdn.example.com/video/101_01_sd.m3u8",
        "videoUrlHd": "https://cdn.example.com/video/101_01_hd.m3u8"
      }
    ]
  }
}
```

---

### 2.3 播放历史模块

#### POST /history/sync
同步播放进度

**请求体**：
```json
{
  "seriesId": 101,
  "episodeId": 1001,
  "progressSeconds": 1250,
  "durationSeconds": 2700,
  "isFinished": false
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "historyId": 5001,
    "lastPlayAt": "2026-07-28T14:30:00.000"
  }
}
```

---

#### GET /history/list
查询播放历史列表

**查询参数**：
- `page`：页码，默认1
- `size`：每页条数，默认20

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 35,
    "page": 1,
    "size": 20,
    "list": [
      {
        "historyId": 5001,
        "seriesId": 101,
        "episodeId": 1001,
        "seriesTitle": "示例剧集",
        "episodeNumber": 1,
        "coverUrl": "https://cdn.example.com/cover/101.jpg",
        "progressSeconds": 1250,
        "durationSeconds": 2700,
        "isFinished": false,
        "lastPlayAt": "2026-07-28T14:30:00.000"
      }
    ]
  }
}
```

---

#### DELETE /history/{historyId}
删除单条播放历史

**路径参数**：`historyId` — 历史记录ID

**响应**：统一返回结构，`data` 为 `null`

---

#### DELETE /history/batch
批量删除播放历史

**请求体**：
```json
{
  "historyIds": [5001, 5002, 5003]
}
```

**响应**：统一返回结构

---

### 2.4 收藏模块

#### POST /favorite
收藏剧集

**请求体**：
```json
{
  "seriesId": 101
}
```

**响应**：统一返回结构

---

#### DELETE /favorite/{seriesId}
取消收藏

**路径参数**：`seriesId` — 剧集ID

**响应**：统一返回结构

---

#### GET /favorite/list
收藏列表

**查询参数**：
- `page`：页码，默认1
- `size`：每页条数，默认20

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 10,
    "page": 1,
    "size": 20,
    "list": [
      {
        "favoriteId": 3001,
        "seriesId": 101,
        "title": "示例剧集",
        "coverUrl": "https://cdn.example.com/cover/101.jpg",
        "totalEpisodes": 24,
        "rating": 8.5,
        "createdAt": "2026-07-28T10:00:00.000"
      }
    ]
  }
}
```

---

### 2.5 下载任务同步模块（客户端状态上报）

#### POST /download/sync
同步下载任务状态（用于多设备任务状态备份，可选）

**请求体**：
```json
{
  "episodeId": 1001,
  "taskStatus": 3,
  "totalBytes": 536870912,
  "downloadedBytes": 536870912
}
```

**响应**：统一返回结构

---

## 三、接口安全与限流

- **HTTPS 强制**：所有接口仅开放 HTTPS 访问
- **设备标识校验**：`X-Device-Id` 为必填头，缺失返回 401
- **限流策略**：单设备每接口 100次/分钟，超出返回 429
- **敏感操作日志**：播放进度同步、收藏操作记录服务端日志，保留30天

---

> 说明：本文档为后端对外暴露的完整接口契约，前后端开发以此为基准进行联调。接口变更需同步更新本文档并通知相关方。
