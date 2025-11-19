package com.mz.quickstart;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

/**
 * @author mz
 * @description: DeepSeek
 * @date 2025/11/8 15:54
 */
@SpringBootTest
public class TestDeepSeek {

    @Test
    public void testDeepSeek(@Autowired DeepSeekChatModel deepSeekChatModel) {
        String call = deepSeekChatModel.call("你好，你是谁");
        System.out.println(call);
    }

    @Test
    public void testDeepSeekStream(@Autowired DeepSeekChatModel deepSeekChatModel) {
        Flux<String> stream = deepSeekChatModel.stream("你好，你是谁");
        stream.toIterable().forEach(System.out::println);
    }

    @Test
    public void testChatOptions(@Autowired DeepSeekChatModel deepSeekChatModel) {
        DeepSeekChatOptions build = DeepSeekChatOptions.builder()
                .temperature(1.9D)
                .build();
        Prompt prompt = new Prompt("请写一句诗描述清晨", build);

        ChatResponse call = deepSeekChatModel.call(prompt);
        System.out.println(call.getResult().getOutput().getText());
    }

    @Test
    public void testDeepSeekReasoning(@Autowired DeepSeekChatModel deepSeekChatModel) {
        Prompt prompt = new Prompt("你好，你是谁");
        ChatResponse response = deepSeekChatModel.call(prompt);

        DeepSeekAssistantMessage message = (DeepSeekAssistantMessage) response.getResult().getOutput();
        System.out.println(message.getReasoningContent());
        System.out.println("-----------------------------");
        System.out.println(message.getText());
    }

    @Test
    public void testDeepSeekStreamReasoning(@Autowired DeepSeekChatModel deepSeekChatModel) {
        Flux<ChatResponse> stream = deepSeekChatModel
                .stream(new Prompt("你好，你是谁"));

        stream.toIterable().forEach(chatResponse -> {
            DeepSeekAssistantMessage message = (DeepSeekAssistantMessage) chatResponse.getResult().getOutput();
            System.out.println(message.getReasoningContent());
        });
        System.out.println("-----------------------------");

        stream.toIterable().forEach(chatResponse ->
                System.out.println(chatResponse.getResult().getOutput().getText()));
    }

}
