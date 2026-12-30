package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.ChatConversation;
import com.juntroy.dormdrop.domain.ChatMessage;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.ChatConversationMapper;
import com.juntroy.dormdrop.mapper.ChatMessageMapper;
import com.juntroy.dormdrop.mapper.GoodsMapper;
import com.juntroy.dormdrop.mapper.OrdersMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.SendMessageRequest;
import com.juntroy.dormdrop.request.StartChatRequest;
import com.juntroy.dormdrop.request.vo.ChatConversationVo;
import com.juntroy.dormdrop.request.vo.ChatMessageListVo;
import com.juntroy.dormdrop.service.ChatService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 买卖家聊天Service实现
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class ChatServiceImpl implements ChatService {

    private static final int MAX_TEXT_LENGTH = 1000;

    private static final int MAX_LAST_MESSAGE_LENGTH = 100;

    @Resource
    private ChatConversationMapper chatConversationMapper;
    @Resource
    private ChatMessageMapper chatMessageMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsMapper goodsMapper;

    @Override
    public Integer startConversation(Long userId, StartChatRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        Long buyerId;
        Long merchantId;
        if (request.getOrderId() != null) {
            Orders order = ordersMapper.selectById(request.getOrderId());
            if (order == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
            }
            if (Objects.equals(order.getUserId(), userId)) {
                buyerId = userId;
                merchantId = order.getMerchantId();
            } else if (Objects.equals(order.getMerchantId(), userId)) {
                buyerId = order.getUserId();
                merchantId = userId;
            } else {
                throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
            }
        } else if (request.getGoodsId() != null) {
            Goods goods = goodsMapper.selectById(request.getGoodsId());
            if (goods == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
            }
            merchantId = goods.getMerchantId();
            if (merchantId == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品商家信息异常");
            }
            if (Objects.equals(merchantId, userId)) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "不能和自己聊天");
            }
            buyerId = userId;
        } else if (request.getMerchantId() != null) {
            merchantId = request.getMerchantId();
            if (Objects.equals(merchantId, userId)) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "不能和自己聊天");
            }
            if (userMapper.selectById(merchantId) == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "商家不存在");
            }
            buyerId = userId;
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "缺少会话参数");
        }
        if (buyerId == null || merchantId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话参数错误");
        }
        return getOrCreateConversation(buyerId, merchantId);
    }

    @Override
    public Integer getOrCreateConversation(Long buyerId, Long merchantId) {
        if (buyerId == null || merchantId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话参数错误");
        }
        QueryWrapper<ChatConversation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyerId", buyerId);
        queryWrapper.eq("merchantId", merchantId);
        ChatConversation conversation = chatConversationMapper.selectOne(queryWrapper);
        if (conversation != null) {
            return conversation.getId();
        }
        ChatConversation newConversation = new ChatConversation();
        newConversation.setBuyerId(buyerId);
        newConversation.setMerchantId(merchantId);
        newConversation.setCreateTime(new Date());
        try {
            chatConversationMapper.insert(newConversation);
            return newConversation.getId();
        } catch (DuplicateKeyException e) {
            ChatConversation existConversation = chatConversationMapper.selectOne(queryWrapper);
            if (existConversation == null) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建会话失败");
            }
            return existConversation.getId();
        }
    }

    @Override
    public List<ChatConversationVo> listConversations(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        QueryWrapper<ChatConversation> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper.eq("buyerId", userId).or().eq("merchantId", userId));
        queryWrapper.orderByDesc("lastMessageTime");
        queryWrapper.orderByDesc("id");
        List<ChatConversation> conversations = chatConversationMapper.selectList(queryWrapper);
        List<ChatConversationVo> result = new ArrayList<>();
        Map<Long, User> userCache = new HashMap<>();
        for (ChatConversation conversation : conversations) {
            ChatConversationVo vo = new ChatConversationVo();
            BeanUtils.copyProperties(conversation, vo);
            Long peerId = getPeerId(conversation, userId);
            vo.setPeerId(peerId);
            User peer = getCachedUser(userCache, peerId);
            if (peer != null) {
                vo.setPeerName(peer.getUsername());
                vo.setPeerAvatar(peer.getAvatarUrl());
            }
            QueryWrapper<ChatMessage> unreadWrapper = new QueryWrapper<>();
            unreadWrapper.eq("conversationId", conversation.getId());
            unreadWrapper.eq("receiverId", userId);
            unreadWrapper.eq("isRead", 0);
            vo.setUnreadCount(chatMessageMapper.selectCount(unreadWrapper));
            result.add(vo);
        }
        return result;
    }

    @Override
    public ChatMessageListVo getMessages(Long userId, Integer conversationId, Integer lastId) {
        ChatConversation conversation = validateConversation(userId, conversationId);
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("conversationId", conversationId);
        if (lastId != null) {
            queryWrapper.gt("id", lastId);
        }
        queryWrapper.orderByAsc("id");
        List<ChatMessage> messages = chatMessageMapper.selectList(queryWrapper);

        // 查看消息时自动将收到的未读消息标记为已读
        QueryWrapper<ChatMessage> readWrapper = new QueryWrapper<>();
        readWrapper.eq("conversationId", conversationId);
        readWrapper.eq("receiverId", userId);
        readWrapper.eq("isRead", 0);
        ChatMessage readUpdate = new ChatMessage();
        readUpdate.setIsRead(1);
        chatMessageMapper.update(readUpdate, readWrapper);

        ChatMessageListVo vo = new ChatMessageListVo();
        vo.setConversationId(conversationId);
        Long peerId = getPeerId(conversation, userId);
        vo.setPeerId(peerId);
        User peer = userMapper.selectById(peerId);
        if (peer != null) {
            vo.setPeerName(peer.getUsername());
            vo.setPeerAvatar(peer.getAvatarUrl());
        }
        vo.setMessages(messages);
        return vo;
    }

    @Override
    public Boolean sendTextMessage(Long userId, SendMessageRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null || request.getConversationId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话ID不能为空");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容不能为空");
        }
        String content = request.getContent().trim();
        if (content.length() > MAX_TEXT_LENGTH) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容过长");
        }
        ChatConversation conversation = validateConversation(userId, request.getConversationId());
        Long receiverId = getPeerId(conversation, userId);
        Date now = new Date();
        ChatMessage message = new ChatMessage();
        message.setConversationId(conversation.getId());
        message.setSenderId(userId);
        message.setReceiverId(receiverId);
        message.setMessageType("text");
        message.setContent(content);
        message.setIsRead(0);
        message.setCreateTime(now);
        chatMessageMapper.insert(message);
        updateConversationLastMessage(conversation.getId(), content, "text", now);
        return true;
    }

    @Override
    public Boolean sendImageMessage(Long userId, Integer conversationId, MultipartFile file) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (conversationId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择图片");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传图片文件");
        }
        ChatConversation conversation = validateConversation(userId, conversationId);
        String imageUrl = imgUploadUtil.handleChatFileUpload(userId, file);
        createImageMessage(conversation, userId, imageUrl);
        return true;
    }

    @Override
    public void sendImageToConversation(Long senderId, Integer conversationId, String imageUrl) {
        ChatConversation conversation = validateConversation(senderId, conversationId);
        if (StringUtils.isBlank(imageUrl)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片地址不能为空");
        }
        createImageMessage(conversation, senderId, imageUrl);
    }

    private void createImageMessage(ChatConversation conversation, Long senderId, String imageUrl) {
        Long receiverId = getPeerId(conversation, senderId);
        Date now = new Date();
        ChatMessage message = new ChatMessage();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageType("image");
        message.setContent(imageUrl);
        message.setIsRead(0);
        message.setCreateTime(now);
        chatMessageMapper.insert(message);
        updateConversationLastMessage(conversation.getId(), "[图片]", "image", now);
    }

    private ChatConversation validateConversation(Long userId, Integer conversationId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (conversationId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "会话ID不能为空");
        }
        ChatConversation conversation = chatConversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "会话不存在");
        }
        if (!Objects.equals(conversation.getBuyerId(), userId)
                && !Objects.equals(conversation.getMerchantId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        return conversation;
    }

    private Long getPeerId(ChatConversation conversation, Long userId) {
        if (Objects.equals(conversation.getBuyerId(), userId)) {
            return conversation.getMerchantId();
        }
        return conversation.getBuyerId();
    }

    private User getCachedUser(Map<Long, User> userCache, Long userId) {
        if (userId == null) {
            return null;
        }
        if (userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        User user = userMapper.selectById(userId);
        userCache.put(userId, user);
        return user;
    }

    private void updateConversationLastMessage(Integer conversationId, String content,
                                               String messageType, Date time) {
        String lastMessage = content;
        if (lastMessage != null && lastMessage.length() > MAX_LAST_MESSAGE_LENGTH) {
            lastMessage = lastMessage.substring(0, MAX_LAST_MESSAGE_LENGTH);
        }
        ChatConversation update = new ChatConversation();
        update.setId(conversationId);
        update.setLastMessage(lastMessage);
        update.setLastMessageType(messageType);
        update.setLastMessageTime(time);
        chatConversationMapper.updateById(update);
    }
}
