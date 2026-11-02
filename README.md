# AI 编程小助手（ai-code-helper）

> 基于 **Spring Boot 4 + LangChain4j + Vue 3** 构建的智能编程问答应用。支持 **SSE 流式输出**、**多轮会话记忆**、**RAG 知识库检索**、**工具调用（Tool Calling）**与 **MCP 扩展**，助力编程学习与求职面试。

---

## 📖 项目简介

AI 编程小助手是一个全栈 AI 对话应用，前端提供类似聊天室的交互界面，后端接入阿里云 **通义千问（Qwen）** 大模型。它专注于 4 个方向：

1. **规划清晰的编程学习路线**
2. **提供项目学习建议**
3. **给出程序员求职全流程指南**（简历优化、投递技巧等）
4. **分享高频面试题和面试技巧**

除了基础的智能问答，项目还完整实践了当前主流的 AI 应用开发技术：

| 能力 | 说明 |
| --- | --- |
| ⚡ SSE 流式输出 | 后端以 `Flux<ServerSentEvent>` 推流，前端打字机式实时渲染，告别漫长等待 |
| 🧠 多轮会话记忆 | 通过 `@MemoryId` 隔离不同用户会话，每会话独立保存最近 10 条消息 |
| 📚 RAG 检索增强 | 加载本地知识库文档，按段落切分后向量化入库，问答时检索最相关片段注入上下文 |
| 🔧 Tool Calling | 内置「面试鸭题目搜索」工具，AI 可自主联网检索相关面试题 |
| 🔌 MCP 协议 | 通过 MCP 客户端接入智谱 `web_search` 工具，扩展 AI 联网搜索能力 |
| 🛡️ 输入护栏 Guardrail | 对用户输入进行敏感词校验，拦截不安全请求 |
| 📊 结构化输出 | 支持将大模型返回的 JSON 自动映射为 Java 对象（`record Report`） |
| 🖥️ Markdown 渲染 + 代码高亮 | 前端用 marked 渲染标题/列表/表格/代码块，highlight.js 高亮，DOMPurify 消毒防 XSS |
| 📋 代码块一键复制 | 每个代码块头部提供语言标签与复制按钮，clipboard API 失败时自动降级 execCommand |
| 👤 用户体系 | 注册 / 登录 / 登出，PBKDF2 + 随机盐存储密码，HttpSession 保持登录态，拦截器保护接口 |
| 🗂️ 历史会话管理 | 每个用户拥有独立会话列表，支持新建 / 切换 / 删除会话，历史消息随时回看 |
| 💾 会话记忆持久化 | `PersistentChatMemoryStore` 落地到数据库（LangChain4j 消息 JSON），重启不丢失上下文 |
| 📡 模型监听器 | `ChatModelListener` 记录每次请求 / 响应 / 异常日志，便于调试 |

## 🏗️ 技术栈

### 后端
- **Java 21** + **Spring Boot 4.1.2**（Web / WebMVC / MyBatis / Lombok）
- **MyBatis**：Controller - Service - Mapper 分层，SQL 统一维护在 `resources/mapper/*.xml`
- **LangChain4j 1.1.0**：AI Service、会话记忆、RAG、Guardrail、Reactor 流式支持
- **langchain4j-community-dashscope**：通义千问 `qwen-max` 对话模型 + `text-embedding-v4` 向量模型
- **langchain4j-mcp**：MCP 客户端与工具提供器
- **MySQL 8**：用户、会话消息与会话记忆持久化，重启不丢失（表统一 `ai_` 前缀）
- **Jsoup**：网页抓取（面试鸭搜索页解析）

### 前端
- **Vue 3.5**（Composition API + `<script setup>`）
- **Axios**：基于 `onDownloadProgress` 手动解析 SSE 协议实现流式接收
- **marked + marked-highlight + highlight.js**：AI 回复的 Markdown 渲染与代码高亮
- **DOMPurify**：对 AI 输出的 HTML 消毒，防止 XSS
- **Vite 5**：开发服务器 + 构建工具

## 📁 项目结构

```
ai-code-helper
├── src/main/java/com/wcf/aicodehelper
│   ├── AiCodeHelperApplication.java        # Spring Boot 启动类（@MapperScan）
│   ├── controller                           # 接口层
│   │   ├── AiController.java               # /ai/chat SSE 流式对话接口（登录校验 + 消息落库）
│   │   ├── UserController.java             # 注册 / 登录 / 登出 / 当前用户
│   │   └── ChatSessionController.java      # 会话新建 / 列表 / 历史 / 重命名 / 删除
│   ├── service                              # 业务层
│   │   ├── UserService.java                # 用户业务逻辑
│   │   └── ChatHistoryService.java         # 会话业务逻辑（含会话归属校验）
│   ├── mapper                               # 数据访问层接口（SQL 见 resources/mapper）
│   │   ├── UserMapper.java
│   │   ├── ChatSessionMapper.java
│   │   ├── ChatMessageMapper.java
│   │   └── ChatMemoryMapper.java
│   ├── model                                # 数据库实体
│   │   ├── User.java
│   │   ├── ChatSession.java
│   │   ├── ChatMessage.java
│   │   └── ChatMemory.java
│   ├── user                                 # 用户体系基础设施
│   │   ├── PasswordUtils.java              # PBKDF2 + 随机盐密码加密
│   │   ├── AuthInterceptor.java            # 登录拦截器（未登录返回 401）
│   │   └── WebConfig.java                  # 注册拦截器与保护路径
│   ├── config
│   │   └── CorsConfig.java                 # 全局跨域配置
│   └── ai
│       ├── AiCodeHelper.java               # 基于 ChatModel 的简单对话示例
│       ├── AiCodeHelperService.java        # AI Service 接口（核心对话能力）
│       ├── AiCodeHelperServiceFactory.java # 工厂模式组装 AI Service（记忆/RAG/工具/MCP）
│       ├── PersistentChatMemoryStore.java  # 会话记忆持久化（存入 MySQL，重启不丢失）
│       ├── config
│       │   └── McpConfig.java              # MCP 客户端配置（智谱 web_search SSE）
│       ├── model
│       │   └── QwenChatModelConfig.java    # 通义千问 ChatModel 配置
│       ├── listener
│       │   └── ChatModelListenerConfig.java# 模型请求/响应/异常日志监听
│       ├── guardrail
│       │   └── SafeInputGuardrail.java     # 输入敏感词护栏
│       ├── tools
│       │   └── InterviewQuestionTool.java  # 面试鸭面试题搜索工具（Jsoup 抓取）
│       └── rag
│           └── RagConfig.java              # RAG 文档加载/切分/向量化/检索配置
├── src/main/resources
│   ├── system-prompt.txt                   # 系统提示词
│   ├── schema.sql                          # MySQL 建表脚本（幂等，启动时自动执行）
│   ├── application.yml / application-local.yml  # 配置文件（local 存放真实密钥）
│   ├── mapper                              # MyBatis SQL 映射文件
│   │   ├── UserMapper.xml
│   │   ├── ChatSessionMapper.xml
│   │   ├── ChatMessageMapper.xml
│   │   └── ChatMemoryMapper.xml
│   └── docs                                # RAG 知识库文档
│       ├── Java 编程学习路线.md
│       ├── 鱼皮的项目学习建议.md
│       ├── 鱼皮的求职指南.md
│       └── 程序员常见面试题.md
├── ai-code-helper-frontend                 # 前端工程
│   ├── index.html
│   ├── vite.config.js                      # 端口 5173 + /api 代理到 8081
│   └── src
│       ├── main.js / App.vue               # 根组件：按登录态切换登录页 / 聊天页
│       ├── components
│       │   ├── LoginView.vue               # 登录 / 注册页
│       │   └── ChatView.vue                # 会话侧栏 + 聊天界面（流式 / 历史加载 / 复制）
│       ├── api
│       │   ├── http.js                     # 统一 axios 实例（withCredentials 保持登录态）
│       │   ├── user.js                     # 用户接口封装
│       │   ├── session.js                  # 会话管理接口封装
│       │   └── chat.js                     # SSE 流式请求封装
│       ├── utils/markdown.js               # Markdown 渲染 + 代码高亮 + XSS 消毒
│       └── style.css
├── pom.xml
└── mvnw / mvnw.cmd                         # Maven 包装器
```

## 🚀 快速开始

### 环境要求
- **JDK 21+**
- **Maven 3.9+**（或直接使用项目自带的 `mvnw`）
- **Node.js 18+**
- **MySQL 8.0+**（本地启动，数据库名 `ai_project`，连接信息见 `application.yml`）
- **阿里云 DashScope API Key**（通义千问，用于对话与向量模型）—— [申请地址](https://dashscope.console.aliyun.com/)
- **智谱 API Key**（可选，用于 MCP 联网搜索工具）—— [申请地址](https://open.bigmodel.cn/)

### 1. 准备数据库

本地 MySQL 中创建库（表由应用启动时自动创建，统一使用 `ai_` 前缀，不会影响库中其他业务表）：

```sql
CREATE DATABASE IF NOT EXISTS wcf DEFAULT CHARACTER SET utf8mb4;
```

数据库连接配置位于 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/xxx?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&useSSL=false&allowMultiQueries=true&allowPublicKeyRetrieval=true
    username: <你的数据库账户>
    password: <你的数据库密码>
  sql:
    init:
      mode: always   # 启动时执行 schema.sql 自动建表（IF NOT EXISTS，幂等）
```

需要自动创建的表：

| 表名 | 说明 |
| --- | --- |
| `ai_user` | 用户（用户名、PBKDF2 密码哈希、盐） |
| `ai_chat_session` | 会话（所属用户、标题、时间） |
| `ai_chat_message` | 完整历史消息（role / content） |
| `ai_chat_memory` | LangChain4j 会话上下文（序列化 JSON） |

### 2. 配置密钥

在 `src/main/resources/application-local.yml` 中填入你的 API Key（该文件已在 `.gitignore` 中忽略，**切勿提交真实密钥**）：

```yaml
langchain4j:
  community:
    dashscope:
      chat-model:
        model-name: qwen-max
        api-key: <你的 DashScope API Key>
      embedding-model:
        model-name: text-embedding-v2
        api-key: <你的 DashScope API Key>
      streaming-chat-model:
        model-name: qwen-max
        api-key: <你的 DashScope API Key>
bigmodel:
  api-key: <你的智谱 API Key>
```

### 3. 启动后端（端口 8081）

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

启动成功后，后端接口基地址为 `http://localhost:8081/api`。

> 💡 首次启动时会自动执行 `schema.sql`，在 `ai_project` 库中创建 `ai_user` / `ai_chat_session` / `ai_chat_message` / `ai_chat_memory` 四张表（`IF NOT EXISTS`，重复启动安全）。
> 💡 首次启动时，`RagConfig` 会自动加载 `src/main/resources/docs` 下的知识库文档，完成切分、向量化并写入向量存储。

### 3. 启动前端（端口 5173）

```bash
cd ai-code-helper-frontend
npm install
npm run dev
```

### 4. 注册登录并开始对话

浏览器访问 [http://localhost:5173](http://localhost:5173)：

1. 在登录页切换到「注册」创建账号（用户名 2-20 字符，密码 6-64 字符），注册成功后自动登录
2. 左侧栏可新建 / 切换 / 删除历史会话，会话按用户隔离，重新登录后仍可查看
3. 输入问题后按 **Enter** 或点击「发送」，AI 回复以打字机效果流式呈现，并自动渲染为 **Markdown**（支持标题、列表、表格、代码块及 **highlight.js 语法高亮**）
4. 空会话页提供示例问题快捷按钮，一键填入试试看

## 🔌 API 接口

> 除注册 / 登录外，以下接口均需登录（Cookie `JSESSIONID`），未登录返回 `401`。

### 用户体系

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/user/register` | 注册，Body：`{"username":"xx","password":"xx"}` |
| POST | `/api/user/login` | 登录，成功写入 HttpSession |
| POST | `/api/user/logout` | 登出，销毁 HttpSession |
| GET | `/api/user/current` | 当前登录用户，未登录返回 401 |

### 历史会话管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/chat-session/create` | 新建会话，返回 `{"sessionId": 1}`（即对话用的 `memoryId`） |
| GET | `/api/chat-session/list` | 当前用户的会话列表（最近更新在前） |
| GET | `/api/chat-session/{id}/messages` | 加载会话历史消息（`role` / `content` / `time`） |
| POST | `/api/chat-session/{id}/rename?title=xxx` | 重命名会话 |
| DELETE | `/api/chat-session/{id}` | 删除会话（连同消息与会话记忆） |

### SSE 流式对话

```
GET /api/ai/chat?memoryId={会话ID}&message={消息内容}
```

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `memoryId` | long | 会话 ID（`chat-session/create` 返回的 `sessionId`），必须归属当前登录用户 |
| `message` | String | 用户发送的消息 |

- **响应类型**：`text/event-stream`（SSE），每个分片格式为 `data:<chunk>\n\n`
- **后端实现**：`AiController` 返回 `Flux<ServerSentEvent<String>>`，由 `AiCodeHelperService#chatStream` 流式生成
- **消息落库**：用户消息在请求开始时保存，AI 完整回复在流结束后保存，用于历史回显

**示例（curl，需先登录并携带 Cookie）：**

```bash
curl -c cookie.txt -X POST -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"123456"}' http://localhost:8081/api/user/login

curl -b cookie.txt -X POST http://localhost:8081/api/chat-session/create

curl -N -b cookie.txt "http://localhost:8081/api/ai/chat?memoryId=1&message=Java%20HashMap%20的底层原理"
```

```
data:HashMap
data: 的
data: 底层...
```

## ⚙️ 核心实现细节

### AI Service 组装（`AiCodeHelperServiceFactory`）

采用**工厂模式**通过 `AiServices.builder()` 手动组装 AI Service 代理对象，将各项能力挂载到同一个接口上：

```java
AiServices.builder(AiCodeHelperService.class)
        .chatModel(myQwenChatModel)                    // 同步对话模型
        .streamingChatModel(qwenStreamingChatModel)    // 流式对话模型
        .chatMemory(chatMemory)                        // 会话记忆（保留最近 10 条）
        .chatMemoryProvider(memoryId -> ...)           // 每个会话独立记忆（持久化到数据库）
        .contentRetriever(contentRetriever)            // RAG 检索器
        .tools(new InterviewQuestionTool())            // 本地工具调用
        .toolProvider(mcpToolProvider)                 // MCP 远程工具
        .build();
```

### 用户体系（`user` 包）

- **注册**：用户名 / 密码做长度校验，密码使用 **PBKDF2WithHmacSHA256 + 32 字节随机盐**（65536 次迭代）哈希后入库，不存明文
- **登录**：校验通过后把 `userId` / `username` 写入 `HttpSession`，浏览器凭 `JSESSIONID` 保持登录态
- **鉴权**：`AuthInterceptor` 保护 `/ai/**`、`/chat-session/**`、`/user/current`、`/user/logout`，未登录统一返回 `401`，并把 `userId` 放入 request 供 Controller 使用
- **数据隔离**：所有会话操作都会校验归属，访问他人会话返回 `403`

### 历史会话与记忆持久化（`chat` 包）

- `chat_session`：会话表（用户、标题、创建 / 更新时间），首条用户消息自动生成标题
- `chat_message`：完整消息表（`role` / `content` / 时间），用于前端历史回显
- `chat_memory`：LangChain4j 会话上下文，`PersistentChatMemoryStore` 使用 `ChatMessageSerializer` 序列化为 JSON 按 `memoryId` 存取
- AI 流式回复在 `Flux` 的 `doOnComplete` 中整体落库，异常时保存已生成部分并追加「生成中断」标记
- 删除会话时级联清理消息与记忆数据

### RAG 流程（`RagConfig`）

```
加载 docs/ 目录文档 → 按段落切分（最大 1000 字符，重叠 200）
→ 为每个片段补充文件名元信息 → text-embedding-v4 向量化 → 入库
→ 检索时返回最相关的 5 条、过滤相似度低于 0.75 的结果
```

### 前端 SSE 解析（`chat.js`）

由于对话请求是 GET 且连接保持不断开，不能直接使用原生 `EventSource`。前端基于 Axios 的 `onDownloadProgress` 回调实时读取 `xhr.responseText`，通过增量对比截取新到达的分片，再按 SSE 协议（以 `\n\n` 分隔事件、提取 `data:` 行）解析，实现真正的实时渲染；同时支持 `AbortController` 主动中断请求（如重开会话时）。

### AI 回复的 Markdown 渲染（`utils/markdown.js`）

AI 消息不再以纯文本展示，而是完整渲染为 Markdown：

- **marked + marked-highlight**：解析标题 / 列表 / 表格 / 引用等语法，并在渲染阶段即完成代码块高亮
- **highlight.js**（按需引入常用语言子集以减小包体积）：标注了语言（如 ` ```java `）时精确高亮，未标注语言时自动检测，识别失败则按纯文本转义
- **DOMPurify**：AI 输出属于外部内容，渲染为 HTML 前统一消毒后再通过 `v-html` 挂载，防止 XSS 注入
- 用户消息仍以纯文本插值展示，天然免疫 XSS
- **代码块一键复制**：渲染时给每个代码块包上「语言标签 + 复制按钮」头部（见 `decorateCodeBlocks`）；因 `v-html` 无法直接绑定事件，复制逻辑由消息列表通过**事件委托**统一处理。复制优先走 `navigator.clipboard` API，被权限/焦点策略拒绝时自动降级为 `execCommand` 兜底；点击后按钮短暂显示「已复制」反馈

## ⚠️ 注意事项

- `application-local.yml` 中的 API Key 属于敏感信息，请勿提交到公开仓库；如已泄露请及时前往对应平台重置。
- `application.yml` 中包含本地数据库账号密码，提交公开仓库前建议改为环境变量（如 `${MYSQL_PASSWORD}`）或移入未跟踪的本地配置文件。
- 会话记忆与历史消息均持久化在 **MySQL**（`ai_*` 表）中，后端重启不会丢失；如需更换库，修改 `spring.datasource` 并调整 `schema.sql` 即可。
- MySQL 中表名统一使用 `ai_` 前缀，避免与库中已有的其余业务表冲突。
- 知识库向量化依赖外部 Embedding 服务：启动入库失败（如配额耗尽、网络异常）只会打印告警，不会阻止应用启动；此时 RAG 检索不可用，配额恢复后重启即可。
- 「面试鸭搜索工具」依赖目标网站的真实页面结构（`.ant-table-cell > a` 选择器），页面改版后可能需要相应调整。
- MCP 联网搜索需配置有效的智谱 API Key，否则相关工具调用会失败（不影响基础对话）。

## 🗺️ 可扩展方向

- [x] 会话记忆持久化到数据库
- [ ] 使用嵌入式 / 独立向量数据库替代内存存储
- [ ] 支持多条知识库文档热更新
- [x] 增加用户体系与历史会话管理
- [ ] Docker 一键部署
