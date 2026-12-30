package com.juntroy.dormdrop.request.vo;

import lombok.Data;

import java.util.Date;

/**
 * 会话列表展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class ChatConversationVo {
    /**
     * 会话ID
     */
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
     * 对方用户ID
     */
    private Long peerId;

    /**
     * 对方昵称
     */
    private String peerName;

    /**
     * 对方头像
     */
    private String peerAvatar;

    /**
     * 最后一条消息内容
     */
    private String lastMessage;

    /**
     * 最后一条消息类型
     */
    private String lastMessageType;

    /**
     * 最后消息时间
     */
    private Date lastMessageTime;

    /**
     * 未读消息数
     */
    private Long unreadCount;
}
