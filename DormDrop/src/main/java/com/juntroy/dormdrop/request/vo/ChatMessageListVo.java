package com.juntroy.dormdrop.request.vo;

import com.juntroy.dormdrop.domain.ChatMessage;
import lombok.Data;

import java.util.List;

/**
 * 聊天消息列表展示对象
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class ChatMessageListVo {
    /**
     * 会话ID
     */
    private Integer conversationId;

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
     * 消息列表
     */
    private List<ChatMessage> messages;
}
