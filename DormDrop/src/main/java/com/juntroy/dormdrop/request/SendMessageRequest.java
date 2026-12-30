package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 发送聊天消息请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class SendMessageRequest {
    /**
     * 会话ID
     */
    private Integer conversationId;

    /**
     * 文本内容
     */
    private String content;
}
