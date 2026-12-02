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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author 吴汇明
 * @School 绥化学院
 * @CreateTime
 */
@Slf4j
@Configuration
public class XiaoZhiAgentConfig {
    @Value("${xiaozhi.rag.ingest-on-startup:false}")
    private boolean ingestOnStartup;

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
        if (!ingestOnStartup) {
            log.info("跳过启动时 RAG 文档入库（xiaozhi.rag.ingest-on-startup=false）");
            return redisEmbeddingStore;
        }
        // 加载文档数据
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("rag",new ApachePdfBoxDocumentParser());
        // 构建向量数据库对象
        DocumentSplitter splitter= DocumentSplitters.recursive(500,100);
        EmbeddingStoreIngestor ingestor= EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore)
                .documentSplitter(splitter)
                .build();
        // 向向量数据库中存储文档数据
        ingestor.ingest(documents);
        log.info("完成 RAG 文档入库，共处理 {} 篇文档", documents.size());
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
