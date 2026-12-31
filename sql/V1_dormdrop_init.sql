-- ============================================================
-- DormDrop 校园宿舍电商平台 完整数据库初始化脚本
-- 适用：MySQL 8.0+
-- 说明：包含全部业务表（原有表 + 收藏/搜索记录/聊天/失物招领/以物换物/拍卖/AI记忆表）
--       全新部署只需执行本脚本，无需再重复执行 V2 ~ V6 增量脚本
--       如需清空重建，请先手动 DROP 对应表再执行本脚本
-- ============================================================

CREATE DATABASE IF NOT EXISTS `dormdrop`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `dormdrop`;

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 头像表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `avatar` (
  `id` int NOT NULL AUTO_INCREMENT,
  `avatarUrl` varchar(500) NOT NULL DEFAULT '' COMMENT '头像链接',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='头像表';

-- ------------------------------------------------------------
-- 2. 学生信息表（注册时校验学号）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `students` (
  `id` int NOT NULL AUTO_INCREMENT,
  `academicNumber` varchar(12) NOT NULL COMMENT '学号',
  `username` varchar(50) NOT NULL DEFAULT '' COMMENT '姓名/昵称',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0男 1女 2未知',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_students_academicNumber` (`academicNumber`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- ------------------------------------------------------------
-- 3. 用户表（普通用户 / 商家 / 管理员）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL DEFAULT '' COMMENT '用户昵称',
  `userAccount` varchar(50) NOT NULL COMMENT '账号',
  `avatarUrl` varchar(500) DEFAULT NULL COMMENT '用户头像',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0男 1女 2未知',
  `userPassword` varchar(100) NOT NULL COMMENT '密码（MD5加盐）',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `score` double DEFAULT 0 COMMENT '评分',
  `userStatus` int DEFAULT 0 COMMENT '状态 0-正常 1-禁用',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint DEFAULT 0 COMMENT '是否删除 0-否 1-是',
  `userRole` int DEFAULT 1 COMMENT '用户角色 0-管理员 1-普通用户 2-商家',
  `academicNumber` varchar(12) DEFAULT NULL COMMENT '学号',
  `tags` varchar(255) DEFAULT NULL COMMENT '标签列表',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_account` (`userAccount`),
  UNIQUE KEY `uk_user_academicNumber` (`academicNumber`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 4. 商品分类表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `goodsClass` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '类型ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品类别表';

-- ------------------------------------------------------------
-- 5. 商品表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `goods` (
  `id` int NOT NULL AUTO_INCREMENT,
  `merchantId` bigint NOT NULL COMMENT '商家ID',
  `goodsName` varchar(100) NOT NULL DEFAULT '' COMMENT '商品名称',
  `goodsImg` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `goodsPrice` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
  `soldNum` int NOT NULL DEFAULT 0 COMMENT '已售数',
  `remainNum` int NOT NULL DEFAULT 0 COMMENT '剩余数量',
  `goodsTime` datetime DEFAULT NULL COMMENT '生产时间',
  `goodsShelf` int DEFAULT NULL COMMENT '保质期（天）',
  `goodsDesc` varchar(1000) DEFAULT NULL COMMENT '商品说明',
  `exchangeNote` varchar(500) DEFAULT NULL COMMENT '换物备注（如：可用XXX交换）',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态 0-正常 1-已下架',
  `goodsClass` int DEFAULT NULL COMMENT '商品类型',
  PRIMARY KEY (`id`),
  KEY `idx_goods_merchantId` (`merchantId`),
  KEY `idx_goods_goodsClass` (`goodsClass`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ------------------------------------------------------------
-- 6. 商品申请表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `goodsApply` (
  `id` int NOT NULL AUTO_INCREMENT,
  `applicantId` bigint NOT NULL COMMENT '申请人ID',
  `goodsName` varchar(100) NOT NULL DEFAULT '' COMMENT '商品名称',
  `goodsImg` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `goodsPrice` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
  `goodsNum` int NOT NULL DEFAULT 0 COMMENT '数量',
  `goodsTime` datetime DEFAULT NULL COMMENT '生产时间',
  `goodsShelf` int DEFAULT NULL COMMENT '保质期（天）',
  `goodsDesc` varchar(1000) DEFAULT NULL COMMENT '商品说明',
  `exchangeNote` varchar(500) DEFAULT NULL COMMENT '换物备注（如：可用XXX交换）',
  `applyTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `handleTime` datetime DEFAULT NULL COMMENT '处理时间',
  `status` varchar(20) NOT NULL DEFAULT '待处理' COMMENT '处理状态：待处理/申请通过/申请驳回/已取消',
  `goodsClass` int DEFAULT NULL COMMENT '商品类型',
  PRIMARY KEY (`id`),
  KEY `idx_goodsApply_applicantId` (`applicantId`),
  KEY `idx_goodsApply_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品申请表';

-- ------------------------------------------------------------
-- 7. 商家申请表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `merchantApply` (
  `id` int NOT NULL AUTO_INCREMENT,
  `applicantId` bigint NOT NULL COMMENT '申请人ID',
  `applyTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `handleTime` datetime DEFAULT NULL COMMENT '处理时间',
  `status` varchar(20) NOT NULL DEFAULT '待处理' COMMENT '处理状态：待处理/申请通过/申请驳回/已取消',
  PRIMARY KEY (`id`),
  KEY `idx_merchantApply_applicantId` (`applicantId`),
  KEY `idx_merchantApply_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家申请表';

-- ------------------------------------------------------------
-- 8. 订单表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `orders` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `userId` bigint NOT NULL COMMENT '用户ID',
  `goodsId` int NOT NULL COMMENT '商品ID',
  `orderNum` int NOT NULL DEFAULT 1 COMMENT '订单数量',
  `totalPrice` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总价',
  `address` varchar(500) DEFAULT NULL COMMENT '配送地址',
  `merchantId` bigint DEFAULT NULL COMMENT '商家ID',
  `orderTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '订单时间',
  `payTime` datetime DEFAULT NULL COMMENT '支付时间',
  `finishTime` datetime DEFAULT NULL COMMENT '完成时间',
  `orderState` varchar(20) NOT NULL DEFAULT '待付款' COMMENT '订单状态：待付款/待发货/配送中/已送达/已完成/已取消',
  `remark` varchar(500) DEFAULT NULL COMMENT '订单备注',
  PRIMARY KEY (`id`),
  KEY `idx_orders_userId` (`userId`),
  KEY `idx_orders_merchantId` (`merchantId`),
  KEY `idx_orders_goodsId` (`goodsId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ------------------------------------------------------------
-- 9. 商品收藏表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `userId` bigint NOT NULL COMMENT '用户ID',
  `goodsId` int NOT NULL COMMENT '商品ID',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_goods` (`userId`, `goodsId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- ------------------------------------------------------------
-- 10. 商品搜索记录表（协同过滤推荐使用）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `searchRecord` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '搜索记录ID',
  `userId` bigint NOT NULL COMMENT '用户ID',
  `keyword` varchar(100) DEFAULT NULL COMMENT '搜索关键词',
  `goodsClass` int DEFAULT NULL COMMENT '搜索时的商品分类',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
  PRIMARY KEY (`id`),
  KEY `idx_searchRecord_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品搜索记录表';

-- ------------------------------------------------------------
-- 11. 买卖家会话表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `chatConversation` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `buyerId` bigint NOT NULL COMMENT '买家ID',
  `merchantId` bigint NOT NULL COMMENT '商家ID',
  `lastMessage` varchar(500) DEFAULT NULL COMMENT '最后一条消息',
  `lastMessageType` varchar(20) DEFAULT 'text' COMMENT '最后消息类型 text/image',
  `lastMessageTime` datetime DEFAULT NULL COMMENT '最后消息时间',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chat_buyer_merchant` (`buyerId`, `merchantId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='买卖家会话表';

-- ------------------------------------------------------------
-- 12. 聊天消息表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `chatMessage` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `conversationId` int NOT NULL COMMENT '会话ID',
  `senderId` bigint NOT NULL COMMENT '发送人ID',
  `receiverId` bigint NOT NULL COMMENT '接收人ID',
  `messageType` varchar(20) NOT NULL DEFAULT 'text' COMMENT '消息类型 text/image',
  `content` varchar(1000) NOT NULL COMMENT '文本内容或图片URL',
  `isRead` tinyint NOT NULL DEFAULT 0 COMMENT '是否已读 0未读 1已读',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_chatMessage_conversationId` (`conversationId`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- ------------------------------------------------------------
-- 13. 失物招领/寻物求助帖子表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `lostFoundPost` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `userId` bigint NOT NULL COMMENT '发布人ID',
  `postType` varchar(20) NOT NULL COMMENT '帖子类型 found-失物招领 lost-寻物求助',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `content` varchar(2000) NOT NULL COMMENT '内容描述',
  `images` varchar(3000) DEFAULT NULL COMMENT '图片地址，多个用逗号分隔',
  `location` varchar(200) DEFAULT NULL COMMENT '地点',
  `contact` varchar(100) NOT NULL COMMENT '联系方式',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_lostFoundPost_postType` (`postType`),
  KEY `idx_lostFoundPost_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领/寻物求助帖子表';

-- ------------------------------------------------------------
-- 14. 失物招领评论表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `lostFoundComment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `postId` int NOT NULL COMMENT '帖子ID',
  `userId` bigint NOT NULL COMMENT '评论人ID',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_lostFoundComment_postId` (`postId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领评论表';

-- ------------------------------------------------------------
-- 15. Spring AI 对话记忆表（AI 助手需要）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `SPRING_AI_CHAT_MEMORY` (
  `conversation_id` varchar(36) NOT NULL,
  `content` text NOT NULL,
  `type` enum('USER','ASSISTANT','SYSTEM','TOOL') NOT NULL,
  `timestamp` timestamp NOT NULL,
  KEY `SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_TIMESTAMP_IDX` (`conversation_id`, `timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Spring AI 对话记忆表';

-- ------------------------------------------------------------
-- 16. 拍卖商品表
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 17. 拍卖出价记录表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `auctionBid` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '出价ID',
  `auctionId` int NOT NULL COMMENT '拍卖ID',
  `bidderId` bigint NOT NULL COMMENT '出价人ID',
  `bidPrice` decimal(10,2) NOT NULL COMMENT '出价金额',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '出价时间',
  PRIMARY KEY (`id`),
  KEY `idx_auctionBid_auctionId` (`auctionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拍卖出价记录表';

-- ------------------------------------------------------------
-- 18. 订单商品评价表
-- ------------------------------------------------------------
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

-- ============================================================
-- 可选初始化数据（首次部署建议执行）
-- ============================================================

-- 商品分类
INSERT IGNORE INTO `goodsClass` (`id`, `name`) VALUES
(1, '食品'),
(2, '电子'),
(3, '美妆'),
(4, '医药'),
(5, '衣装'),
(6, '其他');

-- 默认头像
INSERT IGNORE INTO `avatar` (`id`, `avatarUrl`) VALUES
(1, 'https://api.dicebear.com/7.x/avataaars/svg?seed=DormDrop1'),
(2, 'https://api.dicebear.com/7.x/avataaars/svg?seed=DormDrop2'),
(3, 'https://api.dicebear.com/7.x/avataaars/svg?seed=DormDrop3'),
(4, 'https://api.dicebear.com/7.x/avataaars/svg?seed=DormDrop4');

-- 学生信息（用于测试注册，学号可在后台/数据库自行调整）
INSERT IGNORE INTO `students` (`id`, `academicNumber`, `username`, `gender`, `phone`) VALUES
(1, '2025001', '张三', 0, '13800000001'),
(2, '2025002', '李四', 1, '13800000002'),
(3, '2025003', '王五', 0, '13800000003');

-- 测试账号（密码均为加密后的值：MD5(盐 10086 + 明文)）
-- admin    / admin123   角色：管理员
-- merchant / 12345678   角色：商家
-- user1    / 12345678   角色：普通用户
INSERT IGNORE INTO `user`
(`id`, `username`, `userAccount`, `avatarUrl`, `gender`, `userPassword`, `phone`, `score`, `userStatus`, `isDelete`, `userRole`, `academicNumber`, `tags`)
VALUES
(1, '管理员', 'admin', 'https://api.dicebear.com/7.x/avataaars/svg?seed=Admin', 0,
 'b2a5ba8b5e471e0655d919bb4fc8cea6', '13800000000', 0, 0, 0, 0, NULL, NULL),
(2, '测试商家', 'merchant', 'https://api.dicebear.com/7.x/avataaars/svg?seed=Merchant', 0,
 '6f529af82ca6ed21c942c0e4c8bde832', '13800000002', 0, 0, 0, 2, NULL, NULL),
(3, '测试用户', 'user1', 'https://api.dicebear.com/7.x/avataaars/svg?seed=User1', 0,
 '6f529af82ca6ed21c942c0e4c8bde832', '13800000001', 0, 0, 0, 1, '2025001', NULL);
