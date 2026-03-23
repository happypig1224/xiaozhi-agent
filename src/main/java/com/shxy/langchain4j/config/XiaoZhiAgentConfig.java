package com.shxy.langchain4j.config;

import com.shxy.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.redis.RedisEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@Configuration
public class XiaoZhiAgentConfig {
    @Autowired
    private MongoChatMemoryStore mongoChatMemoryStore;

    @Bean
    public ChatMemoryProvider chatMemoryProviderXiaoZhi() {
        return memoryId -> MessageWindowChatMemory.builder()
                .maxMessages(20)
                .id(memoryId)
                .chatMemoryStore(mongoChatMemoryStore)
                .build();
    }

    @Autowired
    private RedisEmbeddingStore redisEmbeddingStore;
    //1.构建向量数据库操作对象
    @Bean
    public EmbeddingStore store(){
        // 加载文档数据
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("rag",new ApachePdfBoxDocumentParser());
        // 构建向量数据库对象
        DocumentSplitter splitter= DocumentSplitters.recursive(500,100);
        //InMemoryEmbeddingStore store=new InMemoryEmbeddingStore();
        EmbeddingStoreIngestor ingestor= EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore)
                .documentSplitter(splitter)
                .build();
        // 向向量数据库中存储文档数据
        ingestor.ingest(documents);
        return redisEmbeddingStore;
    }
    // 2.构建向量数据库查询对象
    @Bean
    public EmbeddingStoreContentRetriever contentRetriever(){
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(redisEmbeddingStore)
                .minScore(0.5)
                .maxResults(3)
                .build();
    }
}
