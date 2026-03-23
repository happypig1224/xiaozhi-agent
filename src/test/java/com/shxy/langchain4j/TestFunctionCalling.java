package com.shxy.langchain4j;

import com.shxy.langchain4j.assistant.SeparateChatAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@SpringBootTest(classes = XiaoZhiApplication.class)
public class TestFunctionCalling {
    @Autowired
    private SeparateChatAssistant separateChatAssistant;
    @Test
    void testFunctionCalling() {
        String response1 = separateChatAssistant.chat(12L, "1+2等于多少？");
        System.out.println(response1);
        String response2 = separateChatAssistant.chat(12L, "34536的平方根是多少？");
        System.out.println(response2);
    }
}
