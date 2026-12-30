package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.SendMessageRequest;
import com.juntroy.dormdrop.request.StartChatRequest;
import com.juntroy.dormdrop.request.vo.ChatConversationVo;
import com.juntroy.dormdrop.request.vo.ChatMessageListVo;
import com.juntroy.dormdrop.service.ChatService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 买卖家聊天Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/im")
public class ChatController {

    @Resource
    private ChatService chatService;
    @Resource
    private UserService userService;

    /**
     * 发起或获取会话
     */
    @PostMapping("/start")
    public BaseResponse<Integer> start(@RequestBody StartChatRequest startChatRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(chatService.startConversation(loginUser.getId(), startChatRequest));
    }

    /**
     * 获取会话列表
     */
    @GetMapping("/conversations")
    public BaseResponse<List<ChatConversationVo>> conversations(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(chatService.listConversations(loginUser.getId()));
    }

    /**
     * 获取会话消息
     */
    @GetMapping("/messages")
    public BaseResponse<ChatMessageListVo> messages(@RequestParam("conversationId") Integer conversationId,
                                                    Integer lastId, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(chatService.getMessages(loginUser.getId(), conversationId, lastId));
    }

    /**
     * 发送文本消息
     */
    @PostMapping("/send")
    public BaseResponse<Boolean> send(@RequestBody SendMessageRequest sendMessageRequest,
                                      HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(chatService.sendTextMessage(loginUser.getId(), sendMessageRequest));
    }

    /**
     * 上传并发送图片消息
     */
    @PostMapping("/sendImage")
    public BaseResponse<Boolean> sendImage(@RequestParam("conversationId") Integer conversationId,
                                           @RequestParam("file") MultipartFile file,
                                           HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(chatService.sendImageMessage(loginUser.getId(), conversationId, file));
    }
}
