package com.mz.quickstart;

import com.alibaba.cloud.ai.dashscope.api.DashScopeSpeechSynthesisApi;
import com.alibaba.cloud.ai.dashscope.audio.DashScopeSpeechSynthesisModel;
import com.alibaba.cloud.ai.dashscope.audio.DashScopeSpeechSynthesisOptions;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisPrompt;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisResponse;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * @author mz
 * @description: 阿里百炼
 * @date 2025/11/8 15:54
 */
@SpringBootTest
public class TestALI {

    @Test
    public void testQwen(@Autowired DashScopeChatModel dashScopeChatModel) {
        String call = dashScopeChatModel.call("你好，你是谁");
        System.out.println(call);
    }

    @Test
    public void testImage(@Autowired DashScopeImageModel dashScopeImageModel) {
        DashScopeImageOptions options = DashScopeImageOptions.builder()
                .withModel("wan2.5-t2i-preview")
                .build();
        ImageResponse call = dashScopeImageModel.call(new ImagePrompt("秋天枫叶", options));
        System.out.println(call.getResult().getOutput().getUrl());
    }

    @Test
    public void testAudio(@Autowired DashScopeSpeechSynthesisModel speechSynthesisModel) {
        DashScopeSpeechSynthesisOptions options = DashScopeSpeechSynthesisOptions.builder()
//                .voice("Chelsie")    // 人声
//                .speed()    // 语速
//                .model("Qwen3-TTS")    // 模型
//                .responseFormat(DashScopeSpeechSynthesisApi.ResponseFormat.MP3)
                .build();

        SpeechSynthesisResponse response = speechSynthesisModel.call(
                new SpeechSynthesisPrompt("你好呀，我是小莫", options)
        );

        File file = new File(System.getProperty("user.dir") + "/output.mp3");
        try (FileOutputStream out = new FileOutputStream(file)) {
            ByteBuffer buffer = response.getResult().getOutput().getAudio();
            out.write(buffer.array());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testMultimodal(@Autowired DashScopeChatModel dashScopeChatModel) {
        ClassPathResource audioFile = new ClassPathResource("/file/test.png");

        Media media = new Media(MimeTypeUtils.IMAGE_PNG, audioFile);

        DashScopeChatOptions options = DashScopeChatOptions.builder()
                .withMultiModel(true)
                .withModel("qwen-vl-max")
                .build();

        Prompt prompt = Prompt.builder().chatOptions(options)
                .messages(UserMessage.builder().media(media).text("识别图片").build())
                .build();

        ChatResponse response = dashScopeChatModel.call(prompt);

        System.out.println(response.getResult().getOutput().getText());
    }

}
