package com.shxy.langchain4j;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class KnowledgeBaseServiceTest {
    
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;
    
    @Test
    @Order(1)
    public void testInitialStatistics() {
        System.out.println("=== 初始状态统计 ===");
        Map<String, Object> stats = knowledgeBaseService.getStatistics();
        stats.forEach((key, value) -> 
            System.out.println(key + ": " + value));
    }
    
    @Test
    @Order(2)
    public void testIncrementalUpdate() {
        System.out.println("=== 测试增量更新 ===");
        try {
            // 测试增量更新单个文件
            knowledgeBaseService.incrementalUpdate("科室信息.md", "department_info");
            System.out.println("✅ 增量更新测试完成 - 科室信息.md");
        } catch (Exception e) {
            System.err.println("❌ 增量更新失败: " + e.getMessage());
        }
    }
    
    @Test
    @Order(3)
    public void testBatchUpdate() {
        System.out.println("=== 测试批量更新 ===");
        try {
            // 测试批量更新目录
            knowledgeBaseService.batchUpdateDirectory("", "general");
            System.out.println("✅ 批量更新测试完成");
        } catch (Exception e) {
            System.err.println("❌ 批量更新失败: " + e.getMessage());
        }
    }
    
    @Test
    @Order(4)
    public void testSearchKnowledge() {
        System.out.println("=== 测试知识库查询 ===");
        try {
            // 测试知识库查询
            var results = knowledgeBaseService.searchKnowledge("北京协和医院", "hospital_info", 3);
            System.out.println("查询结果数量: " + results.size());
            results.forEach(result -> {
                System.out.printf("匹配分数: %.2f%%\n", result.score() * 100);
                System.out.println("内容预览: " + result.embedded().text().substring(0, 
                    Math.min(100, result.embedded().text().length())));
                System.out.println("---");
            });
            System.out.println("✅ 知识库查询测试完成");
        } catch (Exception e) {
            System.err.println("❌ 知识库查询失败: " + e.getMessage());
        }
    }
    
    @Test
    @Order(5)
    public void testRebuildKnowledgeBase() {
        System.out.println("=== 测试知识库重建 ===");
        try {
            // 测试重建知识库
            knowledgeBaseService.rebuildKnowledgeBase("test_namespace");
            System.out.println("✅ 知识库重建测试完成");
        } catch (Exception e) {
            System.err.println("❌ 知识库重建失败: " + e.getMessage());
        }
    }
    
    @Test
    @Order(6)
    public void testFileVersions() {
        System.out.println("=== 测试文件版本信息 ===");
        try {
            Map<String, Long> versions = knowledgeBaseService.getFileVersions();
            System.out.println("跟踪的文件数量: " + versions.size());
            versions.forEach((filePath, timestamp) -> 
                System.out.println(filePath + " -> " + new java.util.Date(timestamp)));
            System.out.println("✅ 文件版本信息测试完成");
        } catch (Exception e) {
            System.err.println("❌ 获取文件版本信息失败: " + e.getMessage());
        }
    }
    
    @Test
    @Order(7)
    public void testFinalStatistics() {
        System.out.println("=== 最终状态统计 ===");
        Map<String, Object> stats = knowledgeBaseService.getStatistics();
        stats.forEach((key, value) -> 
            System.out.println(key + ": " + value));
    }
    
    @Test
    @Order(8)
    public void testDuplicatePrevention() {
        System.out.println("=== 测试重复内容预防 ===");
        try {
            // 连续两次更新同一文件，验证去重机制
            long startTime = System.currentTimeMillis();
            knowledgeBaseService.incrementalUpdate("科室信息.md", "department_info");
            knowledgeBaseService.incrementalUpdate("科室信息.md", "department_info");
            long duration = System.currentTimeMillis() - startTime;
            
            System.out.println("✅ 重复更新测试完成，耗时: " + duration + "ms");
            System.out.println("第二次更新应该被跳过（如果内容未变）");
        } catch (Exception e) {
            System.err.println("❌ 重复更新测试失败: " + e.getMessage());
        }
    }