-- 订单商品评价表
CREATE TABLE IF NOT EXISTS `orderReview` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `orderId` int NOT NULL COMMENT '订单ID',
  `userId` bigint NOT NULL COMMENT '评价人ID',
  `goodsId` int NOT NULL COMMENT '商品ID',
  `merchantId` bigint NOT NULL COMMENT '商家ID',
  `rating` int NOT NULL COMMENT '评分 1-5 星',
  `content` varchar(1000) NOT NULL COMMENT '评价内容',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_orderReview_orderId` (`orderId`),
  KEY `idx_orderReview_goodsId` (`goodsId`),
  KEY `idx_orderReview_merchantId` (`merchantId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品评价表';
