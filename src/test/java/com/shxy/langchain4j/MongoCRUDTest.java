package com.shxy.langchain4j;

import com.shxy.langchain4j.assistant.MemoryChatAssistant;
import com.shxy.langchain4j.assistant.SeparateChatAssistant;
import com.shxy.langchain4j.entity.ChatMessages;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@SpringBootTest(classes = XiaoZhiApplication.class)
public class MongoCRUDTest {
    @Autowired
    MongoTemplate mongoTemplate;
    @Test
    void testMongoInsert() {
        ChatMessages chatMessages = new ChatMessages();
        chatMessages.setContent("你好");
        mongoTemplate.insert(chatMessages);
    }
    @Test
    void testMongoFind() {
        ChatMessages chatMessages = mongoTemplate.findById("6958aa5dc7c6dc7a8ce67b3c", ChatMessages.class);
        System.out.println(chatMessages);
    }
    @Test
    void testMongoUpdate() {
        Criteria criteria = Criteria.where("_id").is("6958aa5dc7c6dc7a8ce67b3c");
        Query query = new Query(criteria);
        Update update=new Update().set("content","你好，我是小呆呆");
        mongoTemplate.upsert(query,update,ChatMessages.class);
    }
    @Test
    void testMongoDelete() {
        Criteria criteria = Criteria.where("_id").is("6958aa5dc7c6dc7a8ce67b3c");
        Query query = new Query(criteria);
        mongoTemplate.remove(query,ChatMessages.class);
    }
    @Autowired
    SeparateChatAssistant separateChatAssistant;
    @Test
    void testChatMemory() {
        String response = separateChatAssistant.chat(6L, "你是谁？今天几号");
        System.out.println(response);
    }
    @Autowired
    MemoryChatAssistant  memoryChatAssistant;
    @Test
    void testMemoryChat() {
        String response1 = memoryChatAssistant.chat("你好,我是小呆呆");
        System.out.println(response1);

        String response2 = memoryChatAssistant.chat("今年20了");
        System.out.println(response2);

        String response3 = memoryChatAssistant.chat("你知道我是谁吗？");
        System.out.println(response3);
    }
    @Test
    void testMemoryChat2() {
        String response1 = separateChatAssistant.chat(3L,"你好,我是小呆呆");
        System.out.println(response1);

        String response2 = separateChatAssistant.chat(3L,"今年20了");
        System.out.println(response2);

        String response3 = separateChatAssistant.chat(3L,"你知道我是谁吗？");
        System.out.println(response3);
    }
    @Test
    void testMemoryChat3() {
        String response1 = separateChatAssistant.chat2(3L,"我是谁，我多大了？","小呆呆",20);
        System.out.println(response1);
    }
}
