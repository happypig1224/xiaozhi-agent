# XiaoZhi Agent

> 基于 Spring Boot 3、LangChain4j 响应式流与 RAG 检索增强引擎构建的医疗分导诊与自动化预约挂号智能体系统。

[![Java](https://img.shields.io/badge/JDK-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](#环境基线与前置要求)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.6-6DB33F?style=flat-square&logo=springboot&logoColor=white)](#环境基线与前置要求)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-1.0.0--beta3-blue?style=flat-square)](#核心架构与技术特性)
[![Vue](https://img.shields.io/badge/Vue.js-3.5-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)](#工程目录拓扑)
[![Vite](https://img.shields.io/badge/Vite-5.4-646CFF?style=flat-square&logo=vite&logoColor=white)](#工程目录拓扑)

[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](#领域模型与存储设计)
[![MongoDB](https://img.shields.io/badge/MongoDB-ChatMemory-47A248?style=flat-square&logo=mongodb&logoColor=white)](#领域模型与存储设计)
[![Redis](https://img.shields.io/badge/Redis-EmbeddingStore-DC382D?style=flat-square&logo=redis&logoColor=white)](#领域模型与存储设计)
[![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)

---

## 目录
- [核心架构与技术特性](#核心架构与技术特性)
- [业务流水线与状态机](#业务流水线与状态机)
- [工程防御策略与边界保障](#工程防御策略与边界保障)
- [领域模型与存储设计](#领域模型与存储设计)
- [工程目录拓扑](#工程目录拓扑)
- [环境基线与前置要求](#环境基线与前置要求)
- [配置与环境变量](#配置与环境变量)
- [本地开发与部署启动](#本地开发与部署启动)
- [自动化测试与质量门禁](#自动化测试与质量门禁)
- [核心接口协议](#核心接口协议)
- [安全规范与开源协议](#安全规范与开源协议)

---

## 核心架构与技术特性

本系统面向门诊分导诊与自动化挂号场景，将大语言模型的语义理解、工具调用（Function Calling）与医疗业务数据库（MySQL）、会话记忆库（MongoDB）及向量知识库（Redis）结合，提供流式问答、排班号源查询、预约挂号与退号管理能力。

```mermaid
flowchart TD
    User(["终端患者 / 用户"]) -->|"HTTP / SSE 流式对话"| Frontend["前端工作台 Vue 3 + Vite + Element Plus"]
    Frontend -->|"POST /xiaozhi/chat"| Controller["XiaoZhiController"]
    Frontend -->|"GET / DELETE /xiaozhi/appointments"| Controller
    Controller -->|"Flux<String> 响应式流"| Agent["XiaoZhiAgent (LangChain4j AiService)"]

    Agent -->|"上下文窗口 (最近 20 条)"| Memory["MongoChatMemoryStore (MongoDB)"]
    Agent -->|"向量检索 (minScore=0.5, topK=3)"| RAG["EmbeddingStoreContentRetriever (Redis)"]
    Agent -->|"Function Calling"| Tools["AppointmentTools"]

    Tools -->|"号源查询 / 原子扣减 / 回补"| MySQL[("MySQL 8.0 业务库")]
```

系统核心特性如下：
- **响应式流式交互**：后端基于 Project Reactor `Flux<String>` 输出分片响应，前端通过 Fetch 流式读取并实时渲染，降低首字等待延迟。
- **RAG 知识库检索**：启动时支持按需加载 `classpath:rag` 目录下的 PDF 医疗文档，经 `DocumentSplitters.recursive(500, 100)` 切分后存入 `RedisEmbeddingStore`，检索时限定最小相似度阈值 `0.5` 与最大召回条数 `3`。
- **持久化多轮记忆**：通过 `MongoChatMemoryStore` 将对话上下文持久化至 MongoDB，结合 `MessageWindowChatMemory` 保留最近 20 条消息，支持按会话 ID 隔离与历史会话查询。
- **双通道预约管理**：患者既可通过自然语言对话触发挂号、退号与号源查询，也可通过前端侧边栏“我的预约”抽屉直接按姓名筛选并一键取消预约。

---

## 业务流水线与状态机

患者发起挂号或退号请求时，系统按以下状态机流转，确保大语言模型不会在未核对排班或重复预约的情况下写入脏数据：

```mermaid
stateDiagram-v2
    [*] --> 意图识别: 患者输入症状或挂号诉求
    意图识别 --> RAG检索: 咨询科室/就医流程
    意图识别 --> 号源查询: 明确科室/日期/时段
    号源查询 --> 无排班或已约满: remaining_count <= 0
    号源查询 --> 原子扣减号源: remaining_count > 0
    原子扣减号源 --> 写入预约记录: 扣减成功 (affected_rows = 1)
    原子扣减号源 --> 无排班或已约满: 并发扣减失败 (affected_rows = 0)
    写入预约记录 --> 预约成功: 事务提交
    写入预约记录 --> 事务回滚: 写入异常，回补号源
```

---

## 工程防御策略与边界保障

1. **并发防超卖与事务一致性**
   `AppointmentTools.bookAppointment` 与 `cancelAppointment` 均标注 `@Transactional(rollbackFor = Exception.class)`。排班余量扣减与回补不再采用“先查后改”的内存计算方式，而是通过 `DoctorScheduleMapper` 执行数据库原子条件更新（`WHERE id = #{id} AND remaining_count > 0`），从数据库层面杜绝并发超卖。
2. **RAG 文档入库幂等控制**
   `XiaoZhiAgentConfig` 通过 `xiaozhi.rag.ingest-on-startup`（默认 `false`）控制是否在启动时执行 `ingestor.ingest(documents)`，避免服务每次重启向 Redis 重复写入相同向量分片。
3. **全局异常拦截**
   `GlobalExceptionHandler` 统一拦截 `MethodArgumentNotValidException`、`IllegalArgumentException` 与未捕获系统异常，向调用方返回结构化错误码与提示信息，避免暴露内部堆栈。
4. **幻觉 ID 隔离**
   大模型传入 `Appointment` 实体时，服务端强制执行 `appointment.setId(null)`，防止模型幻觉生成的主键干扰数据库自增策略。

---

## 领域模型与存储设计

| 存储引擎 | 核心集合 / 表 | 职责说明 |
| :--- | :--- | :--- |
| **MySQL 8.0** | `appointment` | 存储患者姓名、身份证号、科室、预约日期、时段、医生姓名等预约记录。 |
| **MySQL 8.0** | `doctor_schedule` | 存储医生排班信息，包含 `booked_count`（已约数）与 `remaining_count`（剩余号源）。 |
| **MongoDB** | `chat_messages` | 持久化各会话 `messageId` 对应的历史消息 JSON 序列。 |
| **Redis** | `EmbeddingStore` | 存储医疗知识库 PDF 切分后的向量索引，支撑语义召回。 |

---

## 工程目录拓扑

```text
xiaozhi-agent/
├── src/main/java/com/shxy/langchain4j/
│   ├── XiaoZhiApplication.java          # Spring Boot 启动入口
│   ├── assistant/                       # LangChain4j AiService 接口定义
│   ├── config/                          # RAG、ChatMemory、全局异常处理配置
│   ├── controller/                      # 对话、预约查询/取消、历史会话接口
│   ├── entity/                          # MyBatis-Plus 与 MongoDB 实体
│   ├── mapper/                          # 数据访问层（含原子扣减/回补 SQL）
│   ├── service/                         # 业务服务接口与实现
│   ├── store/                           # MongoChatMemoryStore 记忆持久化
│   ├── task/                            # 排班定时更新任务
│   └── tools/                           # AppointmentTools / CalculatorTools
├── src/test/java/com/shxy/langchain4j/
│   └── tools/AppointmentToolsTest.java  # 挂号/退号核心工具单元测试
├── xiaozhi-ui/                          # Vue 3 + Vite + Element Plus 前端工程
│   └── src/components/ChatWindow.vue    # 流式对话与“我的预约”管理抽屉
├── .env.example                         # 环境变量配置模板
└── pom.xml                              # Maven 依赖与构建配置
```

---

## 环境基线与前置要求

- **JDK**: 17 及以上
- **Maven**: 3.8+
- **Node.js**: 18+（前端构建与本地开发）
- **中间件**: MySQL 8.0、MongoDB 6.0+、Redis（需支持 RediSearch 向量检索模块，如 Redis Stack）

---

## 配置与环境变量

项目支持通过环境变量或 `.env` 文件注入敏感配置，严禁将密钥硬编码提交至代码仓库。完整模板见 [.env.example](.env.example)。

| 环境变量名 | 说明 | 默认值 / 示例 | 是否必填 |
| :--- | :--- | :--- | :--- |
| `OPENAI_API_KEY` | 大模型服务 API 密钥 | `sk-xxxxxx` | **是** |
| `MYSQL_HOST` | MySQL 主机地址 | `127.0.0.1` | **是** |
| `MYSQL_PORT` | MySQL 端口 | `3306` | 否 |
| `MYSQL_DATABASE` | 业务数据库名 | `xiaozhi` | **是** |
| `MYSQL_USERNAME` | 数据库用户名 | `root` | **是** |
| `MYSQL_PASSWORD` | 数据库密码 | `123456` | **是** |
| `MONGODB_URI` | MongoDB 连接串 | `mongodb://127.0.0.1:27017/xiaozhi` | **是** |
| `REDIS_HOST` | Redis 主机地址 | `127.0.0.1` | **是** |
| `REDIS_PORT` | Redis 端口 | `6379` | 否 |

---

## 本地开发与部署启动

### 1. 启动后端服务
```bash
# 复制环境变量模板并填入真实配置
cp .env.example .env

# 编译并启动 Spring Boot 服务
mvn spring-boot:run
```

### 2. 启动前端工作台
```bash
cd xiaozhi-ui
npm install
npm run dev
```

### 3. 服务健康检查
```bash
# 验证预约列表接口连通性
curl -s http://127.0.0.1:8080/xiaozhi/appointments
```

---

## 自动化测试与质量门禁

核心业务逻辑（`AppointmentTools`）已覆盖正常挂号、号源已满拦截、取消预约回补三种场景的单元测试：

```bash
# 编译主源码
mvn compile

# 运行挂号工具单元测试
mvn test -Dtest=AppointmentToolsTest
```

---

## 核心接口协议

| 方法 | 路径 | 说明 |
| :--- | :--- | :--- |
| `POST` | `/xiaozhi/chat` | 发起流式医疗导诊或挂号对话（入参：`memoryId`、`message`） |
| `GET` | `/xiaozhi/appointments` | 查询预约记录列表，支持可选参数 `username`、`idCard` |
| `DELETE` | `/xiaozhi/appointments/{id}` | 根据预约 ID 取消预约并回补对应医生排班余量 |
| `GET` | `/xiaozhi/sessions` | 获取 MongoDB 中已持久化的历史会话 `messageId` 列表 |

---

## 安全规范与开源协议

- 生产环境部署时，请确保 `.env` 文件与数据库凭据不纳入版本控制（已通过 `.gitignore` 忽略）。
- 本项目基于 [MIT License](LICENSE) 开源。
