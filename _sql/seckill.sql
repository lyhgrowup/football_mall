DROP TABLE IF EXISTS `mall_seckill_order`;
DROP TABLE IF EXISTS `mall_seckill_activity`;

CREATE TABLE `mall_seckill_activity` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `goods_id` int unsigned NOT NULL,
  `title` varchar(100) NOT NULL,
  `seckill_price` decimal(10,2) NOT NULL,
  `stock` int unsigned NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint unsigned NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`), KEY `idx_active` (`status`,`start_time`,`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `mall_seckill_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `activity_id` int unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `goods_id` int unsigned NOT NULL,
  `seckill_price` decimal(10,2) NOT NULL,
  `status` tinyint unsigned NOT NULL DEFAULT 0,
  `add_time` datetime NOT NULL,
  PRIMARY KEY (`id`), UNIQUE KEY `uk_user_activity` (`user_id`,`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `mall_seckill_activity` (`goods_id`,`title`,`seckill_price`,`stock`,`start_time`,`end_time`)
SELECT id, CONCAT(name, ' 限时秒杀'), retail_price * 0.8, 20, NOW() - INTERVAL 1 HOUR, NOW() + INTERVAL 7 DAY
FROM mall_goods WHERE is_delete = 0 AND is_on_sale = 1 ORDER BY id LIMIT 1;
