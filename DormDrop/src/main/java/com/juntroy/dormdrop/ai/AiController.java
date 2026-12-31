package com.juntroy.dormdrop.ai;

import com.juntroy.dormdrop.ai.prompt.Prompt;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.vo.ModelVo;
import com.juntroy.dormdrop.service.RecommendService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/model/ai")
public class AiController {
    @Resource(name = "userAi")
    private ChatClient userChatClient;
    @Resource(name = "merchantAi")
    private ChatClient merchantChatClient;
    @Resource
    private UserService userService;
    @Resource
    private RecommendService recommendService;

    /**
     * 新对话欢迎语：基于用户最近关注与协同过滤推荐生成
     */
    @GetMapping("/welcome")
    public BaseResponse<String> welcome(HttpServletRequest request) {
        Long userId = getUserId(request);
        return ResultUtils.success(recommendService.buildWelcomeMessage(userId));
    }

    @RequestMapping(value = "/chat",produces = "text/html;charset=utf-8")
    public Flux<String> chat(@RequestBody ModelVo modelVo, HttpServletRequest  request) {
        String question = modelVo.getPrompt();
        question = question + "\n我的用户ID：" + getUserId(request);
        String chatId = modelVo.getChatId();
        long modelId = modelVo.getModelId();
        String model = getModelName(modelId);
        return userChatClient.prompt()
                .user(question)
                .system(Prompt.userPrompt)
                .advisors(a->a.param(ChatMemory.CONVERSATION_ID,chatId))
                .options(OpenAiChatOptions.builder().model(model).build())
                .stream()
                .content();
    }

    private Long getUserId(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return loginUser.getId();
    }

    String getModelName(long modelId){
        if (modelId == 5){
            return "kimi-k2-thinking";
        }
        if (modelId == 2){
            return "deepseek-v3";
        }
        if (modelId == 3){
            return "deepseek-r1";
        }
        if (modelId == 4){
            return "qwen-max-latest";
        }
        return "qwen-plus";
    }
}
