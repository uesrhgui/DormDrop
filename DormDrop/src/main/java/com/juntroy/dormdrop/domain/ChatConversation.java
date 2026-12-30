package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 买卖家会话表
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@TableName(value = "chatConversation")
@Data
public class ChatConversation {
    /**
     * 会话ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 买家ID
     */
    private Long buyerId;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 最后一条消息内容
     */
    private String lastMessage;

    /**
     * 最后一条消息类型 text/image
     */
    private String lastMessageType;

    /**
     * 最后消息时间
     */
    private Date lastMessageTime;

    /**
     * 创建时间
     */
    private Date createTime;
}
