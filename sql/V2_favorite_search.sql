-- 商品收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `userId` bigint NOT NULL COMMENT '用户ID',
  `goodsId` int NOT NULL COMMENT '商品ID',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_goods` (`userId`, `goodsId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- 商品搜索记录表
CREATE TABLE IF NOT EXISTS `searchRecord` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '搜索记录ID',
  `userId` bigint NOT NULL COMMENT '用户ID',
  `keyword` varchar(100) DEFAULT NULL COMMENT '搜索关键词',
  `goodsClass` int DEFAULT NULL COMMENT '搜索时的商品分类',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
  PRIMARY KEY (`id`),
  KEY `idx_searchRecord_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品搜索记录表';
