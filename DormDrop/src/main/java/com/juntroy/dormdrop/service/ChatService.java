package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.request.SendMessageRequest;
import com.juntroy.dormdrop.request.StartChatRequest;
import com.juntroy.dormdrop.request.vo.ChatConversationVo;
import com.juntroy.dormdrop.request.vo.ChatMessageListVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 买卖家聊天Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface ChatService {

    /**
     * 发起或获取会话
     *
     * @param userId  当前用户ID
     * @param request 发起参数（商品ID/订单ID/商家ID）
     * @return 会话ID
     */
    Integer startConversation(Long userId, StartChatRequest request);

    /**
     * 获取当前用户的会话列表
     */
    List<ChatConversationVo> listConversations(Long userId);

    /**
     * 获取会话消息
     */
    ChatMessageListVo getMessages(Long userId, Integer conversationId, Integer lastId);

    /**
     * 发送文本消息
     */
    Boolean sendTextMessage(Long userId, SendMessageRequest request);

    /**
     * 上传并发送图片消息
     */
    Boolean sendImageMessage(Long userId, Integer conversationId, MultipartFile file);

    /**
     * 获取或创建会话（内部调用）
     */
    Integer getOrCreateConversation(Long buyerId, Long merchantId);

    /**
     * 向指定会话发送图片消息（已上传的图片URL）
     */
    void sendImageToConversation(Long senderId, Integer conversationId, String imageUrl);
}
