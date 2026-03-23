package com.shxy.langchain4j;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@SpringBootTest(classes = XiaoZhiApplication.class)
public class LLMTest {
    @Test
    void testOpenAiChatModel(){
        OpenAiChatModel chat = OpenAiChatModel.builder()
                .apiKey("demo")
                .modelName("gpt-4o-mini")
                .baseUrl("http://langchain4j.dev/demo/openai/v1")
                .build();
        String response = chat.chat("你好");
        System.out.println(response);
    }
    @Autowired
    OpenAiChatModel openAiChatModel;
    //@Autowired
    //ChatLanguageModel chatLanguageModel;
    @Test
    void testGptDemo(){
        String response = openAiChatModel.chat("你是谁？");
        System.out.println(response);
    }
    @Autowired
    OllamaChatModel ollamaChatModel;
    @Test
    void testOllamaChatModel(){
        String response = ollamaChatModel.chat("你是谁？");
        System.out.println(response);
    }
    @Autowired
    QwenChatModel qwenChatModel;
    @Test
    void testDashScopeQwen(){
        String response = qwenChatModel.chat("你是谁？");
        System.out.println(response);
    }
    @Test
    public void testDashScopeWanx(){
       WanxImageModel wanxImageModel= WanxImageModel.builder()
               .apiKey(System.getenv("aliQwen-apikey"))
               .modelName("wanx2.1-t2i-plus")
               .build();
        Response<Image> imageResponse = wanxImageModel.generate("""
                充满科技的未来
                """);
        System.out.println(imageResponse.content().url());

    }
}
