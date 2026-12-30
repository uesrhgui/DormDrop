-- 失物招领/寻物求助帖子表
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

-- 失物招领评论表
CREATE TABLE IF NOT EXISTS `lostFoundComment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `postId` int NOT NULL COMMENT '帖子ID',
  `userId` bigint NOT NULL COMMENT '评论人ID',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_lostFoundComment_postId` (`postId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领评论表';
