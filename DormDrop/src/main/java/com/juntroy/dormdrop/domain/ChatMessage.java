package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 聊天消息表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "chatMessage")
@Data
public class ChatMessage {
    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 会话ID
     */
    private Integer conversationId;

    /**
     * 发送人ID
     */
    private Long senderId;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 消息类型 text/image
     */
    private String messageType;

    /**
     * 文本内容或图片URL
     */
    private String content;

    /**
     * 是否已读 0未读 1已读
     */
    private Integer isRead;

    /**
     * 发送时间
     */
    private Date createTime;
}
