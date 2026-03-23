package com.shxy.langchain4j.assistant;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel",
        chatMemoryProvider = "chatMemoryProvider"
)
public interface MemoryChatAssistant {
    //@UserMessage("你是我的好朋友，请用广东话回答问题，并且添加一些表情符号。 {{it}}")
    @UserMessage("你是我的好朋友，请用广东话回答问题，并且添加一些表情符号。 {{question}}")
    String chat(
           @V("question") String question);
}
