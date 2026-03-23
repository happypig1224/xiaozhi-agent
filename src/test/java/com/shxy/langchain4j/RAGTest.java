package com.shxy.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.document.splitter.DocumentBySentenceSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.HuggingFaceTokenizer;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.List;

@SpringBootTest
public class RAGTest {
//    @Test
//    public void testReadDocument() {
//        //使用FileSystemDocumentLoader读取指定目录下的知识库文档
//        //并使用默认的文档解析器TextDocumentParser对文档进行解析
//        Document document1 = FileSystemDocumentLoader.loadDocument("D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag/测试.txt");
//        System.out.println(document1.text());
//        // 加载单个文档
//        Document document2 = FileSystemDocumentLoader.loadDocument("D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag/file.txt", new
//                TextDocumentParser());
//        // 从一个目录中加载所有文档
//        List<Document> document3 = FileSystemDocumentLoader.loadDocuments("D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag", new
//                TextDocumentParser());
//        // 从一个目录中加载所有的.txt文档
//        PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:*.txt");
//        List<Document> document4 = FileSystemDocumentLoader.loadDocuments("D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag",
//                pathMatcher, new TextDocumentParser());
//        // 打印加载的文档内容
//        document3.forEach(doc -> System.out.println(doc.text()));
//        document4.forEach(doc -> System.out.println(doc.text()));
//
//        // 从一个目录及其子目录中加载所有文档
//        List<Document> document5 =
//                FileSystemDocumentLoader.loadDocumentsRecursively("D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag", new
//                        TextDocumentParser());
//        // 打印加载的文档内容
//        document5.forEach(doc -> System.out.println(doc.text()));
//    }

    /**
     * 解析PDF
     */
    @Test
    public void testParsePDF() {
        Document document = FileSystemDocumentLoader.loadDocument(
                "D:/Java/JavaProject/java-ai-langchain4j/src/main/resources/rag/医院信息.pdf",
                new ApachePdfBoxDocumentParser()
        );
        System.out.println(document);
    }

    @Test
    public void testReadDocumentAndStore() {
        ClassPathResource resource = new ClassPathResource("rag/人工智能.md");
        try {
            String filePath = Paths.get(resource.getURI()).toString();
            Document document = FileSystemDocumentLoader.loadDocument(filePath, new TextDocumentParser());
            InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
            EmbeddingStoreIngestor.ingest(document, embeddingStore);
            System.out.println(embeddingStore);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}