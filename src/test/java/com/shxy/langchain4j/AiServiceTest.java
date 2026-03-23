package com.shxy.langchain4j;


import com.shxy.langchain4j.assistant.Assistant;
import com.shxy.langchain4j.assistant.SeparateChatAssistant;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@SpringBootTest(classes = XiaoZhiApplication.class)
public class AiServiceTest {
    @Autowired
    QwenChatModel qwenChatModel;
    @Test
    public void testAiService1(){
        Assistant assistant=AiServices.create(Assistant.class,qwenChatModel);
        String response = assistant.chat("你是谁？");
        System.out.println(response);
    }
    @Autowired
    Assistant assistant;
    @Test
    public void testAiService2(){
        String response = assistant.chat("你是谁？");
        System.out.println(response);
    }
}
