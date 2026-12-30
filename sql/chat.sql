-- 买卖家会话表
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

-- 聊天消息表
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
