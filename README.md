# XiaoZhi Agent (医疗导诊与挂号智能体)

> 基于 Spring Boot 3、LangChain4j 响应式流与 RAG 检索增强引擎构建的医疗分导诊与自动化预约挂号智能体系统。

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen?style=flat-square)](#)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-1.0.0--beta3-blue?style=flat-square)](#)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.6-6DB33F?style=flat-square&logo=springboot&logoColor=white)](#)
[![Java](https://img.shields.io/badge/JDK-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](#)
[![Vue](https://img.shields.io/badge/Vue.js-3.5-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)](#)
[![Vite](https://img.shields.io/badge/Vite-5.4-646CFF?style=flat-square&logo=vite&logoColor=white)](#)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](#)
[![MongoDB](https://img.shields.io/badge/MongoDB-ChatMemory-47A248?style=flat-square&logo=mongodb&logoColor=white)](#)
[![Redis](https://img.shields.io/badge/Redis-EmbeddingStore-DC382D?style=flat-square&logo=redis&logoColor=white)](#)
[![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)

---

## 目录
- [系统架构与交互拓扑](#系统架构与交互拓扑)
- [核心技术特性](#核心技术特性)
- [业务流水线与状态流转](#业务流水线与状态流转)
- [工程防御策略与鲁棒性保障](#工程防御策略与鲁棒性保障)
- [数据模型与存储设计](#数据模型与存储设计)
- [工程目录结构](#工程目录结构)
- [环境基线与依赖版本](#环境基线与依赖版本)
- [配置说明与环境变量](#配置说明与环境变量)
- [本地开发与部署启动](#本地开发与部署启动)
- [自动化测试与质量验证](#自动化测试与质量验证)
- [核心接口协议](#核心接口协议)
- [安全规范与开源协议](#安全规范与开源协议)

---

## 系统架构与交互拓扑

本系统面向门诊分导诊与挂号服务场景，将大型语言模型的语义理解与推理能力与医疗业务数据库（MySQL）、会话记忆库（MongoDB）及向量知识库（Redis）结合，提供流式交互、号源查询、意图分流与预约事务处理。

```mermaid
flowchart TD
    User([终端患者/用户]) -->|HTTP / SSE 流式输入| Frontend[前端工作台 Vue 3 + Vite + Element Plus]
    Frontend -->|POST /xiaozhi/chat| Controller[控制器层 XiaoZhiController]
    Controller -->|响应式流 Flux<String>| Agent[智能体核心 XiaoZhiAgent (LangChain4j AiService)]
    
    subgraph AgentRuntime [智能体编排运行时]
        Agent -->|多轮对话记忆提取/持久化| Memory[MongoChatMemoryStore (MongoDB)]
        Agent -->|临床与科室知识向量召回| Retriever[EmbeddingStoreContentRetriever]
        Retriever -->|余弦相似度检索 (Score >= 0.5)| VectorStore[(Redis 向量数据库)]
        Agent -->|Function Calling 意图调度| Tools[工具集 AppointmentTools / CalculatorTools]
    end

    subgraph ServiceLayer [业务与数据持久层]
        Tools -->|科室排班检索与号源校验| ScheduleService[DoctorScheduleService]
        Tools -->|挂号单写入与幂等核销| ApptService[AppointmentService]
        ScheduleService -->|MyBatis-Plus ORM| DB[(MySQL 8.0 主数据库)]
        ApptService -->|MyBatis-Plus ORM| DB
        Scheduler[定时任务 ScheduleUpdater] -->|CRON 自动滚动生成排班| ScheduleService
    end

    AgentRuntime -->|流式文本分块推送| Frontend
```

---

## 核心技术特性

1. **响应式流式对话通道**：后端基于 Spring WebFlux 与 Reactor 框架，通过 `Flux<String>` 协议下发流式应答，显著降低首包等待延迟（TTFT），前端配合动态打字机效果实现无卡顿交互。
2. **多租户会话持久化与窗口隔离**：采用 `MongoChatMemoryStore` 实现基于独立 `memoryId` 的多轮会话状态物理持久化，结合 `MessageWindowChatMemory(20)` 滑动窗口机制，在保留近期关键上下文的同时规避 Token 膨胀。
3. **分层 RAG 检索增强体系**：通过 Apache PDFBox 解析院内科室、就医指南与专家专长等非结构化文档，使用 `DocumentSplitters.recursive(500, 100)` 切分段落并注入 1024 维向量空间，通过余弦相似度门禁过滤低置信度内容。
4. **确定性工具调用与挂号事务**：通过 LangChain4j 的 `@Tool` 注解暴露原子业务方法，由智能体在多轮会话中自主识别关键就诊要素（姓名、身份证、科室、日期、时段、医生），执行跨表状态核验与挂号操作。
5. **排班滚动维护**：内置定时任务机制，按预设计划自动向前滚动医生号源容量，实现测试与演示环境下的号源连续性。

---

## 业务流水线与状态流转

挂号业务具备不可逆与确定性要求，智能体在执行预约操作前需严格核验必要前置条件。

```mermaid
stateDiagram-v2
    [*] --> 意图识别与要素抽取
    意图识别与要素抽取 --> 信息缺失待补充: 缺少姓名/身份证/科室/日期/时段
    信息缺失待补充 --> 意图识别与要素抽取: 用户补全信息
    意图识别与要素抽取 --> 查询号源可用性: 必填要素齐备
    查询号源可用性 --> 无可约号源: 当前时段无排班或余量归零
    无可约号源 --> 推荐替代方案: 引导用户更换日期或科室
    查询号源可用性 --> 待用户确认: 检测到可用号源
    待用户确认 --> 执行预约挂号: 用户明确确认挂号
    执行预约挂号 --> 冲突校验失败: 同一科室同一时段已有挂号
    执行预约挂号 --> 预约成功: 写入挂号记录并扣减余量
    预约成功 --> [*]
    
    [*] --> 取消预约流程
    取消预约流程 --> 匹配历史预约: 依据身份与时段查询
    匹配历史预约 --> 记录不存在: 校验未通过
    匹配历史预约 --> 删除挂号并返还号源: 校验通过
    删除挂号并返还号源 --> [*]
```

---

## 工程防御策略与鲁棒性保障

1. **防范大模型自增主键幻觉**：在执行挂号入库前，后端工具层通过 `appointment.setId(null)` 强制清除大模型可能推断生成的虚假主键 ID，完全由数据库自增序列保障实体主键唯一性，消除越权覆写隐患。
2. **重复挂号拦截机制**：在执行落库前先行调用 `appointmentService.getOne(...)` 执行复合条件查询，若同一用户在相同科室与日期时段已存在预约，立即终止写入并提示用户，防止并发或重复指令导致的脏数据。
3. **号源原子变更与排班联动**：当预约明确指定医生时，校验对应医生在 `doctor_schedule` 表中的 `remaining_count`，校验通过后同步更新已约数量与剩余数量；取消预约时自动将占用号源归还，保障库存强一致。
4. **知识检索置信度过滤**：配置 `minScore(0.5)` 作为检索召回底线，低于该阈值的切片内容坚决不进入 Prompt 上下文，防止因向量漂移引发跨科室乱导诊。

---

## 数据模型与存储设计

### 1. 关系型数据库结构 (MySQL)

* **挂号预约明细表 (`appointment`)**

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | PRIMARY KEY, AUTO_INCREMENT | 挂号主键 |
| `username` | `VARCHAR(50)` | NOT NULL | 就诊人姓名 |
| `id_card` | `VARCHAR(18)` | NOT NULL | 18 位身份证号码 |
| `department` | `VARCHAR(50)` | NOT NULL | 挂号科室 |
| `date` | `VARCHAR(10)` | NOT NULL | 挂号日期 (YYYY-MM-DD) |
| `time` | `VARCHAR(10)` | NOT NULL | 就诊时段 (上午 / 下午) |
| `doctor_name` | `VARCHAR(50)` | NULL | 指定医生姓名 (可为空) |

* **医生排班与号源表 (`doctor_schedule`)**

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | PRIMARY KEY, AUTO_INCREMENT | 排班主键 |
| `department_name` | `VARCHAR(100)` | NOT NULL | 科室名称 |
| `doctor_name` | `VARCHAR(100)` | NOT NULL | 医生姓名 |
| `doctor_level` | `VARCHAR(50)` | NULL | 职称 (主任医师/副主任医师等) |
| `schedule_date` | `DATE` | NOT NULL | 排班日期 |
| `schedule_time` | `VARCHAR(50)` | NOT NULL | 时段 (上午 / 下午) |
| `max_capacity` | `INT` | DEFAULT 0 | 初始最大容量 |
| `booked_count` | `INT` | DEFAULT 0 | 已预约数量 |
| `remaining_count` | `INT` | DEFAULT 0 | 剩余可用数量 |

* **索引定义**：
  * `idx_department_date` 建立于 `(department_name, schedule_date, schedule_time)`
  * `idx_doctor_name` 建立于 `(doctor_name)`
  * `idx_schedule_date` 建立于 `(schedule_date)`

### 2. 文档存储结构 (MongoDB)

* **集合名**：`chatMessages`
* **文档模式**：
  ```json
  {
    "_id": "ObjectId(...)",
    "memoryId": 10001,
    "content": "[{\"type\":\"USER\",\"text\":\"我想挂口腔科赵医生的号\"},{\"type\":\"AI\",\"text\":\"好的，请提供就诊日期...\"}]"
  }
  ```

---

## 工程目录结构

```
xiaozhi-agent/
├── .env.example                               # 环境变量配置模板
├── LICENSE                                    # 开源许可证
├── pom.xml                                    # 后端 Maven 依赖定义
├── src/
│   ├── main/
│   │   ├── java/com/shxy/langchain4j/
│   │   │   ├── XiaoZhiApplication.java        # 应用程序启动入口
│   │   │   ├── assistant/                     # LangChain4j 声明式智能体接口
│   │   │   ├── config/                        # 向量库/检索器/会话配置
│   │   │   ├── controller/                    # 外部交互 HTTP 控制器
│   │   │   ├── entity/                        # 数据实体与传输对象
│   │   │   ├── mapper/                        # MyBatis-Plus 数据访问层
│   │   │   ├── service/                       # 核心业务服务接口与实现
│   │   │   ├── store/                         # MongoDB 会话存储扩展
│   │   │   ├── task/                          # 排班定时调度维护器
│   │   │   └── tools/                         # Function Calling 工具实现
│   │   └── resources/
│   │       ├── application.yaml               # 主配置文件
│   │       ├── database_script.sql            # 数据库结构与初始化脚本
│   │       ├── prompttemplate/                # 智能体 System Prompt 模板
│   │       └── rag/                           # 临床与科室向量知识库原文件
│   └── test/java/com/shxy/langchain4j/         # 自动化单测与组件联调套件
└── xiaozhi-ui/                                # 前端工程
    ├── package.json                           # 前端依赖配置
    ├── vite.config.js                         # Vite 构建与代理配置
    └── src/
        ├── App.vue                            # 顶层视图组件
        ├── main.js                            # 入口脚本
        └── components/
            └── ChatWindow.vue                 # 智能体主交互工作台
```

---

## 环境基线与依赖版本

| 组件 | 版本基线 | 说明 |
| :--- | :--- | :--- |
| **JDK** | OpenJDK 17 或 Oracle JDK 17+ | 启用 Sealed 类与原生模式支持 |
| **Spring Boot** | 3.2.6 | 核心业务容器框架 |
| **LangChain4j** | 1.0.0-beta3 | 大模型编排与 Agent 框架 |
| **Node.js** | 18.x / 20.x | 前端工程运行环境 |
| **MySQL** | 8.0+ | 核心事务数据库 |
| **MongoDB** | 5.0+ | 多轮对话持久化库 |
| **Redis** | 6.2+ | 向量特征检索库 |

---

## 配置说明与环境变量

在启动系统前，请参照根目录下的 [.env.example](.env.example) 准备配置环境：

| 参数项 | 说明 | 对应配置文件路径 | 必填 |
| :--- | :--- | :--- | :--- |
| `DASHSCOPE_API_KEY` | 阿里云百炼/通义千问 API 密钥 | `langchain4j.community.dashscope.chat-model.api-key` | **是** |
| `MYSQL_URL` | MySQL 连接地址 | `spring.datasource.url` | **是** |
| `MYSQL_USERNAME` | MySQL 用户名 | `spring.datasource.username` | **是** |
| `MYSQL_PASSWORD` | MySQL 密码 | `spring.datasource.password` | **是** |
| `MONGODB_HOST` | MongoDB 服务主机 | `spring.data.mongodb.host` | **是** |
| `MONGODB_PORT` | MongoDB 端口 (默认 27017) | `spring.data.mongodb.port` | 否 |
| `REDIS_HOST` | Redis 向量库地址 | `EmbeddingStoreConfig.java` / 配置项 | **是** |

---

## 本地开发与部署启动

### 步骤一：初始化数据源

连接本地 MySQL 服务并执行建表脚本：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS langchain4j_xiaozhi DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p langchain4j_xiaozhi < src/main/resources/database_script.sql
```

确保本地 MongoDB（27017）与 Redis（6379）已正常启动并可连通。

### 步骤二：构建并启动后端

```bash
# 编译并打包应用
mvn clean package -DskipTests

# 启动 Spring Boot 服务
java -jar target/xiaozhi-agent-1.0-SNAPSHOT.jar
```

服务就绪后，访问在线 API 文档：`http://localhost:8080/doc.html`

### 步骤三：启动前端界面

```bash
cd xiaozhi-ui
npm install
npm run dev
```

前端服务默认监听 `http://localhost:5173`，通过代理转发向后端的 `/xiaozhi` 路由发送交互请求。

---

## 自动化测试与质量验证

项目中包含完整的数据持久化、大模型调用与 RAG 向量检索验证用例：

```bash
# 执行全量单元测试
mvn test
```

核心测试覆盖模块清单：
- `AiServiceTest`：智能体声明式服务初始化与流式通信测试
- `AppointmentServiceTest`：挂号单 CRUD 与业务幂等性验证
- `ChatMemoryTest`：会话记忆滑动窗口隔离与读取验证
- `EmbeddingTest`：向量化模型维度与相似度计算验证
- `KnowledgeBaseServiceTest`：RAG 知识库切片分割与向量落库测试
- `MongoCRUDTest`：MongoDB 历史消息序列化与反序列化测试
- `TestFunctionCalling`：挂号与取消工具的方法签名与参数校验

---

## 核心接口协议

### 交互对话端点

* **路径**：`POST /xiaozhi/chat`
* **Content-Type**：`application/json`
* **Produce-Type**：`text/html;charset=UTF-8` (流式推送)
* **请求示例**：
  ```json
  {
    "memoryId": 10001,
    "message": "我想挂下周一上午口腔科赵医生的号"
  }
  ```
* **响应**：按文本分块持续输出的流式字符串，直至模型生成终结标记。

---

## 安全规范与开源协议

1. **隐私合规**：患者身份证号码与姓名仅在挂号事务闭环内部流转，严禁将未脱敏的用户身份信息传输至非认证的第三方统计插件。
2. **密钥保护**：生产部署环境务必通过外部系统环境变量或 KMS 管理大模型 API Key 与数据库凭据，严禁直接硬编码提交至公开仓库。
3. **开源许可**：本项目遵循 [MIT License](LICENSE) 开源协议。
