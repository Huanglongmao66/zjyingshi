-- ============================================
-- 追剧影视（zjyingshi）数据库初始化脚本
-- 数据库：MySQL 8.0
-- 字符集：utf8mb4
-- ============================================

CREATE DATABASE IF NOT EXISTS zjyingshi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zjyingshi;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `device_id` VARCHAR(64) NOT NULL COMMENT '设备标识',
  `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_id` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(32) NOT NULL COMMENT '分类名称',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序权重',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 剧集表
CREATE TABLE IF NOT EXISTS `series` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '剧集ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `title` VARCHAR(128) NOT NULL COMMENT '剧集名称',
  `cover_url` VARCHAR(512) NOT NULL COMMENT '封面图',
  `description` TEXT COMMENT '简介',
  `region` VARCHAR(32) DEFAULT NULL COMMENT '地区',
  `year` INT DEFAULT NULL COMMENT '年份',
  `rating` DECIMAL(2,1) DEFAULT 0.0 COMMENT '评分',
  `total_episodes` INT NOT NULL DEFAULT 0 COMMENT '总集数',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0下架 1上架',
  `is_hot` TINYINT NOT NULL DEFAULT 0 COMMENT '是否热门',
  `is_new` TINYINT NOT NULL DEFAULT 0 COMMENT '是否最新',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status_hot` (`status`, `is_hot`),
  KEY `idx_status_new` (`status`, `is_new`),
  KEY `idx_year` (`year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧集表';

-- 集数表
CREATE TABLE IF NOT EXISTS `episode` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '集数ID',
  `series_id` BIGINT NOT NULL COMMENT '剧集ID',
  `episode_number` INT NOT NULL COMMENT '集号',
  `title` VARCHAR(128) DEFAULT NULL COMMENT '本集标题',
  `duration` INT DEFAULT 0 COMMENT '时长（秒）',
  `video_url` VARCHAR(512) NOT NULL COMMENT '视频地址',
  `video_url_hd` VARCHAR(512) DEFAULT NULL COMMENT '高清地址',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0下架 1上架',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_series_episode` (`series_id`, `episode_number`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集数表';

-- 播放记录表
CREATE TABLE IF NOT EXISTS `play_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `series_id` BIGINT NOT NULL COMMENT '剧集ID',
  `episode_id` BIGINT NOT NULL COMMENT '集数ID',
  `progress_seconds` INT NOT NULL DEFAULT 0 COMMENT '当前进度（秒）',
  `duration_seconds` INT NOT NULL DEFAULT 0 COMMENT '总时长（秒）',
  `is_finished` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已看完',
  `last_play_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最后播放时间',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_episode` (`user_id`, `episode_id`),
  KEY `idx_user_id_last_play` (`user_id`, `last_play_at`),
  KEY `idx_series_id` (`series_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='播放记录表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `series_id` BIGINT NOT NULL COMMENT '剧集ID',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_series` (`user_id`, `series_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_series_id` (`series_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 下载任务表
CREATE TABLE IF NOT EXISTS `download_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `series_id` BIGINT NOT NULL COMMENT '剧集ID',
  `episode_id` BIGINT NOT NULL COMMENT '集数ID',
  `task_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0等待 1下载中 2暂停 3完成 4失败',
  `local_path` VARCHAR(512) DEFAULT NULL COMMENT '本地路径',
  `total_bytes` BIGINT NOT NULL DEFAULT 0 COMMENT '总字节数',
  `downloaded_bytes` BIGINT NOT NULL DEFAULT 0 COMMENT '已下载字节数',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_episode` (`user_id`, `episode_id`),
  KEY `idx_user_status` (`user_id`, `task_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='下载任务表';

-- 用户配置表
CREATE TABLE IF NOT EXISTS `user_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `play_speed` VARCHAR(8) NOT NULL DEFAULT '1.0' COMMENT '默认倍速',
  `default_quality` VARCHAR(16) NOT NULL DEFAULT 'sd' COMMENT '默认画质 sd/hd',
  `auto_play` TINYINT NOT NULL DEFAULT 1 COMMENT '自动播放 0关 1开',
  `mute_default` TINYINT NOT NULL DEFAULT 0 COMMENT '默认静音 0关 1开',
  `updated_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户配置表';

-- ============================================
-- 初始分类数据
-- ============================================
INSERT INTO `category` (`name`, `sort_order`) VALUES
('电视剧', 1),
('电影', 2),
('综艺', 3),
('动漫', 4);
