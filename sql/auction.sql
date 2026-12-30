-- 拍卖商品表
CREATE TABLE IF NOT EXISTS `auctionItem` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '拍卖ID',
  `merchantId` bigint NOT NULL COMMENT '商家ID',
  `goodsId` int DEFAULT NULL COMMENT '成交后生成的商品ID',
  `goodsName` varchar(100) NOT NULL COMMENT '商品名称',
  `goodsImg` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `goodsDesc` varchar(1000) DEFAULT NULL COMMENT '商品描述',
  `startPrice` decimal(10,2) NOT NULL COMMENT '起拍价',
  `minIncrement` decimal(10,2) NOT NULL COMMENT '最低加价',
  `expectedPrice` decimal(10,2) NOT NULL COMMENT '预估价（仅发布商家可见）',
  `currentPrice` decimal(10,2) NOT NULL COMMENT '当前最高价',
  `highestBidderId` bigint DEFAULT NULL COMMENT '最高出价人ID',
  `highestBidTime` datetime DEFAULT NULL COMMENT '最高出价时间',
  `endTime` datetime NOT NULL COMMENT '截止时间',
  `status` varchar(20) NOT NULL DEFAULT '进行中' COMMENT '状态：进行中/已成交/已流拍',
  `orderId` int DEFAULT NULL COMMENT '成交生成的订单ID',
  `settleTime` datetime DEFAULT NULL COMMENT '结算时间',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_auctionItem_merchantId` (`merchantId`),
  KEY `idx_auctionItem_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拍卖商品表';

-- 拍卖出价记录表
CREATE TABLE IF NOT EXISTS `auctionBid` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '出价ID',
  `auctionId` int NOT NULL COMMENT '拍卖ID',
  `bidderId` bigint NOT NULL COMMENT '出价人ID',
  `bidPrice` decimal(10,2) NOT NULL COMMENT '出价金额',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '出价时间',
  PRIMARY KEY (`id`),
  KEY `idx_auctionBid_auctionId` (`auctionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拍卖出价记录表';
