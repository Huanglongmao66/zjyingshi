-- ============================================
-- 追剧影视 测试数据脚本
-- ============================================
USE zjyingshi;

-- 清空旧数据（分类保留，只清剧集和集数）
DELETE FROM episode;
DELETE FROM series;

-- ============================================
-- 电视剧 (category_id=1)
-- ============================================
INSERT INTO series (category_id, title, cover_url, description, region, year, rating, total_episodes, status, is_hot, is_new) VALUES
(1, '长风渡', 'http://10.0.2.2:8080/covers/drama1.jpg', '古装传奇，讲述少年郎与才女的江湖爱情故事', '中国大陆', 2024, 8.5, 40, 1, 1, 1),
(1, '故宫春梦', 'http://10.0.2.2:8080/covers/drama2.jpg', '大型古装言情剧，宫廷中的爱恨情仇', '中国大陆', 2024, 9.2, 36, 1, 1, 0),
(1, '愈见', 'http://10.0.2.2:8080/covers/drama3.jpg', '都市情感大战，两个灵魂的碰撞与治愈', '中国大陆', 2024, 8.0, 28, 1, 0, 1),
(1, '青竹引', 'http://10.0.2.2:8080/covers/drama4.jpg', '国风年代剧，竹林中的神秘传说', '中国大陆', 2023, 8.8, 32, 1, 1, 0),
(1, '雨夜追凶', 'http://10.0.2.2:8080/covers/drama5.jpg', '刑侦悬疑剧，雨夜中的连环命案', '中国大陆', 2024, 9.0, 24, 1, 1, 1);

-- ============================================
-- 电影 (category_id=2)
-- ============================================
INSERT INTO series (category_id, title, cover_url, description, region, year, rating, total_episodes, status, is_hot, is_new) VALUES
(2, '苍峰战魂', 'http://10.0.2.2:8080/covers/movie1.jpg', '史诗奇幻冒险，少年英雄的崛起之路', '中国大陆', 2024, 8.7, 1, 1, 1, 1),
(2, '遇见小美好', 'http://10.0.2.2:8080/covers/movie2.jpg', '都市浪漫爱情，秋天的甜蜜邂逅', '中国大陆', 2024, 8.2, 1, 1, 0, 1),
(2, '铁血狼烟', 'http://10.0.2.2:8080/covers/movie3.jpg', '古代战争史诗，一寸山河一寸血', '中国大陆', 2023, 9.1, 1, 1, 1, 0),
(2, '夜城谜影', 'http://10.0.2.2:8080/covers/movie4.jpg', '科幻惊悚，霓虹灯下的暗影真相', '中国大陆', 2024, 8.4, 1, 1, 1, 1);

-- ============================================
-- 综艺 (category_id=3)
-- ============================================
INSERT INTO series (category_id, title, cover_url, description, region, year, rating, total_episodes, status, is_hot, is_new) VALUES
(3, '快乐大本营', 'http://10.0.2.2:8080/covers/variety1.jpg', '经典综艺游戏秀，每周六晚20:20播出', '中国大陆', 2024, 8.6, 48, 1, 1, 1),
(3, '山野挑战', 'http://10.0.2.2:8080/covers/variety2.jpg', '户外冒险真人秀，全员集结挑战自然', '中国大陆', 2024, 8.3, 24, 1, 0, 1),
(3, '舌尖厨神大赛', 'http://10.0.2.2:8080/covers/variety3.jpg', '美食竞技真人秀，顶级厨艺对决', '中国大陆', 2024, 8.9, 12, 1, 1, 0);

-- ============================================
-- 动漫 (category_id=4)
-- ============================================
INSERT INTO series (category_id, title, cover_url, description, region, year, rating, total_episodes, status, is_hot, is_new) VALUES
(4, '梦之神', 'http://10.0.2.2:8080/covers/anime1.jpg', '奇幻冒险动漫，少年剑士的修行之旅', '日本', 2024, 9.3, 24, 1, 1, 1),
(4, '铁甲纪元', 'http://10.0.2.2:8080/covers/anime2.jpg', '科幻机甲动画，都市中的机械战神', '日本', 2024, 8.8, 26, 1, 1, 0),
(4, '樱花物语', 'http://10.0.2.2:8080/covers/anime3.jpg', '校园青春治愈动画，樱花树下的回忆', '日本', 2023, 8.5, 12, 1, 0, 1);

-- ============================================
-- 集数数据
-- ============================================
-- 长风渡 (series_id=1, 40集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 1, n, CONCAT('第', n, '集'), 2700, CONCAT('https://video.example.com/changfengdu/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3) b
) nums
WHERE n <= 40;

-- 故宫春梦 (series_id=2, 36集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 2, n, CONCAT('第', n, '集'), 2700, CONCAT('https://video.example.com/gugongchunmeng/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3) b
) nums
WHERE n <= 36;

-- 愈见 (series_id=3, 28集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 3, n, CONCAT('第', n, '集'), 2700, CONCAT('https://video.example.com/yujian/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2) b
) nums
WHERE n <= 28;

-- 青竹引 (series_id=4, 32集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 4, n, CONCAT('第', n, '集'), 2700, CONCAT('https://video.example.com/qingzhuyin/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3) b
) nums
WHERE n <= 32;

-- 雨夜追凶 (series_id=5, 24集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 5, n, CONCAT('第', n, '集'), 2700, CONCAT('https://video.example.com/yeyizhuixiong/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2) b
) nums
WHERE n <= 24;

-- 电影 (每个1集)
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status) VALUES
(6, 1, '正片', 5400, 'https://video.example.com/cangfengzhanhun.mp4', 1),
(7, 1, '正片', 5400, 'https://video.example.com/yuijianxiaomeihao.mp4', 1),
(8, 1, '正片', 6000, 'https://video.example.com/tiexuelangyan.mp4', 1),
(9, 1, '正片', 5400, 'https://video.example.com/yechengmiying.mp4', 1);

-- 综艺
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 10, n, CONCAT('第', n, '期'), 3600, CONCAT('https://video.example.com/kuaile/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4) b
) nums
WHERE n <= 48;

INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 11, n, CONCAT('第', n, '期'), 3600, CONCAT('https://video.example.com/shanye/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2) b
) nums
WHERE n <= 24;

INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 12, n, CONCAT('第', n, '期'), 3600, CONCAT('https://video.example.com/chushen/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1) b
) nums
WHERE n <= 12;

-- 动漫
INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 13, n, CONCAT('第', n, '话'), 1440, CONCAT('https://video.example.com/mengzhishen/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2) b
) nums
WHERE n <= 24;

INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 14, n, CONCAT('第', n, '话'), 1440, CONCAT('https://video.example.com/tiejishi/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2) b
) nums
WHERE n <= 26;

INSERT INTO episode (series_id, episode_number, title, duration, video_url, status)
SELECT 15, n, CONCAT('第', n, '话'), 1440, CONCAT('https://video.example.com/yinghuawuyu/ep', n, '.mp4'), 1
FROM (
    SELECT a.N + b.N * 10 + 1 AS n
    FROM (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 AS N UNION SELECT 1) b
) nums
WHERE n <= 12;
