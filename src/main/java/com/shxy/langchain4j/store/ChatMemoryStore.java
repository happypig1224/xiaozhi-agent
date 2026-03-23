//package com.shxy.langchain4j.store;
//
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.shxy.langchain4j.entity.ChatMessages;
//import com.shxy.langchain4j.entity.ChatSessions;
//import com.shxy.langchain4j.service.ChatMessagesService;
//import com.shxy.langchain4j.service.ChatSessionsService;
//import dev.langchain4j.data.message.ChatMessage;
//import dev.langchain4j.data.message.ChatMessageDeserializer;
//import dev.langchain4j.data.message.ChatMessageSerializer;
//import dev.langchain4j.data.message.AiMessage;
//import dev.langchain4j.data.message.UserMessage;
//import dev.langchain4j.data.message.SystemMessage;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @Author 吴汇明
// * @School 绥化学院
// * @CreateTime
// */
//@Component
//public class ChatMemoryStore implements dev.langchain4j.store.memory.chat.ChatMemoryStore {
//    @Autowired
//    private ChatMessagesService chatMessagesService;
//    @Autowired
//    private ChatSessionsService chatSessionsService;
//
//    public List<ChatMessage> getMessages(Object memoryId) {
//        //1.先根据记忆ID(即用户发起的会话ID)查询会话
//        ChatSessions sessions = chatSessionsService.getMessageByMemoryId(memoryId);
//        if (sessions == null) {
//            return List.of();
//        }
//        //2.根据会话ID查询消息列表
//        List<ChatMessage> chatMessageList = new ArrayList<>();
//        List<ChatMessages> chatMessagesList = chatMessagesService.getMessageList(sessions.getSessionId());
//        if (chatMessagesList.isEmpty()) {
//            return List.of();
//        }
//        for (ChatMessages chatMessages : chatMessagesList) {
//            String content = chatMessages.getContent();
//            ChatMessage chatMessage = ChatMessageDeserializer.messageFromJson(content);
//            chatMessageList.add(chatMessage);
//        }
//        return chatMessageList;
//    }
//
//    @Override
//    public void updateMessages(Object memoryId, List<ChatMessage> list) {
//        //1.先根据记忆ID(即用户ID)查询会话
//        ChatSessions sessions = chatSessionsService.getMessageByMemoryId(memoryId);
//        if (sessions == null) {
//            return;
//        }
//        //2.根据会话ID删除消息列表
//        chatMessagesService.deleteBySessionId(sessions.getSessionId());
//        List<ChatMessages> chatMessagesList = new ArrayList<>();
//        //3.根据会话ID插入新的消息列表
//        for (ChatMessage chatMessage : list) {
//            ChatMessages chatMessages = new ChatMessages();
//            chatMessages.setSessionId(sessions.getSessionId());
//
//            // 设置角色类型
//            if (chatMessage instanceof UserMessage) {
//                chatMessages.setRole("USER");
//            } else if (chatMessage instanceof AiMessage) {
//                chatMessages.setRole("AI");
//            } else if (chatMessage instanceof SystemMessage) {
//                chatMessages.setRole("SYSTEM");
//            } else {
//                chatMessages.setRole("UNKNOWN");
//            }
//
//            // 将ChatMessage对象序列化为JSON字符串存储
//            String content = ChatMessageSerializer.messageToJson(chatMessage);
//            chatMessages.setContent(content);
//            chatMessagesList.add(chatMessages);
//        }
//        chatMessagesService.saveBatch(chatMessagesList);
//    }
//
//    @Override
//    public void deleteMessages(Object memoryId) {
//        //1.先根据记忆ID(即用户发起的会话ID)查询会话
//        ChatSessions sessions = chatSessionsService.getMessageByMemoryId(memoryId);
//        if (sessions == null) {
//            return;
//        }
//        //2.根据会话ID删除消息列表
//        chatMessagesService.deleteBySessionId(sessions.getSessionId());
//    }
//
//}