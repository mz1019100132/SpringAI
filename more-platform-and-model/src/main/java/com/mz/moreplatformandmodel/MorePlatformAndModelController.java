package com.mz.moreplatformandmodel;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * @author mz
 * @description: TODO
 * @date 2025/11/20 19:36
 */
@RestController
public class MorePlatformAndModelController {

    private final Map<String, ChatModel> platforms;

    public MorePlatformAndModelController(DeepSeekChatModel deepSeekChatModel,
                                          DashScopeChatModel dashScopeChatModel) {
        platforms = new HashMap<>();
        platforms.put("deepseek",deepSeekChatModel);
        platforms.put("dashscope",dashScopeChatModel);
    }


    @RequestMapping(value = "chat", produces = "text/stream;charset=UTF-8")
    public Flux<String> chat(String message, MorePlatformAndModelOptions options) {
        ChatModel chatModel = platforms.get(options.getPlatform());
        ChatClient.Builder builder = ChatClient.builder(chatModel);

        ChatClient chatClient = builder.defaultOptions(
                ChatOptions.builder()
                        .temperature(options.getTemperature())
                        .model(options.getModel())
                        .build()
        ).build();

        Flux<String> content = chatClient.prompt().user(message).stream().content();
        return content;

    }
}
