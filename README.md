# 追剧影视（zjyingshi）

一款专注于剧集观看的轻量化 Android 追剧 APP，配套 Kotlin SpringBoot 后端服务，提供热门推荐、分类浏览、搜索发现、高清在线播放、离线下载、播放进度云端同步等完整追剧体验。

---

## 技术栈

| 端 | 技术 |
|----|------|
| Android 客户端 | Kotlin + Jetpack Compose + Media3 + Retrofit + OkHttp + Coroutine + Flow + Room + DataStore + FileDownloader + Coil |
| 后端服务 | Kotlin + SpringBoot + MySQL 8.0 + Redis 6.0+ |

- 前后端统一 Kotlin 技术栈，保障代码一致性与团队人效
- MVVM + 分层洁净架构，严格解耦 UI / 业务 / 数据层
- 全量代码标准化注释，支持自动化文档生成

---

## 项目文档索引

| 文档 | 路径 | 说明 |
|------|------|------|
| 开发技术规范 | [手机追剧APP-Kotlin 开发技术规范 Spec.md](手机追剧APP-Kotlin%20开发技术规范%20Spec.md) | 技术栈、框架选型、编码规范、性能约束 |
| 立项说明 & SRS | [docs/01-立项说明与SRS需求文档.md](docs/01-立项说明与SRS需求文档.md) | 项目背景、目标、范围、功能/非功能需求 |
| 开发任务规划 | [docs/02-开发任务规划与开发过程.md](docs/02-开发任务规划与开发过程.md) | WBS任务分解、里程碑、Git Flow、质量门禁 |
| 数据库设计 | [docs/03-数据库设计.md](docs/03-数据库设计.md) | ER逻辑、表结构、索引、Redis缓存、DDL脚本 |
| API 接口文档 | [docs/04-API接口文档.md](docs/04-API接口文档.md) | RESTful接口契约、请求响应示例、错误码 |
| 部署手册 | [docs/05-部署手册.md](docs/05-部署手册.md) | 服务端环境搭建、数据库/Redis/后端/Nginx部署、Android打包 |
| 布局与UI规范 | [docs/06-布局文档与UI规范.md](docs/06-布局文档与UI规范.md) | 页面布局、导航结构、配色/字体/间距规范、Compose分层 |
| 用户手册 | [docs/07-用户手册与软件使用说明.md](docs/07-用户手册与软件使用说明.md) | 安装指南、功能使用、常见问题（面向终端用户） |
| 合规文档 | [docs/08-合规文档.md](docs/08-合规文档.md) | 隐私政策、权限说明、未成年人保护、法律法规遵循 |

---

## 快速开始

### 客户端（Android）

1. 使用 Android Studio 最新稳定版打开项目
2. 确保 Gradle 同步成功
3. Debug 模式默认连接本地后端 `http://10.0.2.2:8080`，如需修改请编辑 `app/build.gradle.kts` 中的 `BASE_URL`
4. 连接设备或启动模拟器（API 28+）
5. 点击 Run 运行

### 后端（Kotlin SpringBoot）

1. 使用 IntelliJ IDEA 打开后端项目
2. 配置 `application.yml` 中的数据库与 Redis 连接
3. 执行数据库初始化脚本（见数据库设计文档）
4. 运行主类启动服务

### 生产部署

请参考 [部署手册](docs/05-部署手册.md) 完成：
- MySQL 8.0 + Redis 6.0 安装与配置
- 后端服务 Systemd 服务化
- Nginx 反向代理与 HTTPS
- Android 正式签名打包

---

## 项目结构（规划）

```
zjyingshi/
├── android-app/              # Android 客户端
│   ├── app/src/main/java/
│   │   ├── ui/               # Compose UI 层
│   │   ├── viewmodel/        # ViewModel 层
│   │   ├── repository/       # 数据仓库层
│   │   ├── network/          # 网络请求层
│   │   ├── database/         # Room 数据库层
│   │   ├── player/           # Media3 播放器封装
│   │   └── utils/            # 工具类
│   └── ...
├── server/                   # Kotlin SpringBoot 后端
│   ├── src/main/kotlin/
│   │   ├── controller/       # 接口控制器
│   │   ├── service/          # 业务逻辑层
│   │   ├── repository/       # 数据访问层
│   │   ├── entity/           # 实体/数据类
│   │   ├── config/           # 配置类
│   │   └── util/             # 工具类
│   └── ...
├── docs/                     # 项目文档
└── README.md
```

---

## 核心功能

- [x] 首页推荐（热门 / 最新 / 编辑推荐）
- [x] 分类浏览与筛选（电视剧 / 电影 / 综艺 / 动漫）
- [x] 剧集搜索（模糊查询 + 历史记录）
- [x] 剧集详情与集数列表
- [x] 高清视频播放（HLS/MP4，倍速 / 画质 / 手势控制）
- [x] 播放进度云端同步
- [x] 收藏追剧
- [x] 离线下载（断点续传 / 后台下载）
- [x] 用户设置（倍速 / 画质 / 自动播放 / 静音）

---

## 合规与隐私

- 仅申请必要权限（网络、存储、通知），不采集 IMEI / MAC / 位置 / 通讯录
- 全量数据传输采用 HTTPS TLS 1.2/1.3 加密
- 符合《个人信息保护法》《网络安全法》《未成年人保护法》
- 详细说明见 [合规文档](docs/08-合规文档.md)

---

## 版本信息

- 文档版本：V1.0
- 编制日期：2026-07-28
- 项目阶段：立项与设计完成，待开发启动

---

> 说明：本文档库为项目基准文档，开发过程中技术规范、接口契约、数据库设计等变更需同步更新对应文档。
