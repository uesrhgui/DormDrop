package com.juntroy.dormdrop.ai;

import com.juntroy.dormdrop.ai.mcp.UserMcp;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Configuration
public class AiConfig {
    
    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                //默认是  chatMemoryRepository(new InMemoryChatMemoryRepository())
                .chatMemoryRepository(jdbcChatMemoryRepository) // 设置存储库
                .maxMessages(10) // 记忆窗口大小（保留最近的10条消息）
                .build();
    }

    @Bean(name = "userAi")
    public ChatClient userAi(OpenAiChatModel model, ChatMemory chatMemory,UserMcp userMcp) {
        return ChatClient.builder(model)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultTools(userMcp)
                .build();
    }

    @Bean(name = "merchantAi")
    public ChatClient merchantAi(OpenAiChatModel model, ChatMemory chatMemory) {
        return ChatClient.builder(model)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }
}