package com.shxy.langchain4j.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import org.springframework.stereotype.Component;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@Component
@AiService(
        wiringMode = EXPLICIT,
        chatModel = "qwenChatModel",
        /*chatMemory = "chatMemory",*/
        chatMemoryProvider = "chatMemoryProvider",
        tools = "calculatorTools"
)
public interface SeparateChatAssistant {
    //@SystemMessage("你是健康助手，只能回答与健康相关的问题")
    @SystemMessage(fromResource = "prompttemplate/prompt-system.txt")
    @UserMessage("你是我的好朋友，请用广东话回答问题，并且添加一些表情符号。 {{userMessage}}")
    String chat(@MemoryId Long memoryId, @V("userMessage") String userMessage);

    @SystemMessage(fromResource = "prompttemplate/prompt-system.txt")
    String chat2(
            @MemoryId Long memoryId,
            @UserMessage String userMessage,
            @V("username") String username,
            @V("age") int age);
}
