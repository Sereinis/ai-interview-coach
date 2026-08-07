# AI Interview Coach

基于 Spring AI、PostgreSQL/PGVector 和 Vue 3 构建的多用户 AI 面试教练平台。

用户可以上传自己的学习资料，系统会完成文档解析、文本分块和向量化，然后通过 RAG（Retrieval-Augmented Generation，检索增强生成）回答问题，并提供模拟面试、追问和回答评价功能。

> 项目定位：Java 后端 / AI 应用开发实习求职项目。重点展示 Spring Boot、Spring AI、RAG、向量数据库、JWT 安全和 Vue 前后端联调能力。

## 功能概览

- 用户注册、登录、个人资料修改
- JWT Access Token + Refresh Token 自动刷新
- Refresh Token 轮换、安全退出和修改密码后令牌撤销
- TXT/PDF 文档上传、解析、TextChunk 分块
- Embedding 向量生成与 PGVector 存储
- 基于用户隔离的知识库管理和相似度检索
- 相似度阈值过滤，减少无关文本进入上下文
- 普通 AI 对话和 RAG 问答
- SSE 流式输出，浏览器实时显示模型回答
- 模拟面试：生成题目、提交回答、追问、评价、历史记录和统计
- Vue 3 前端工作台、路由守卫、Axios 请求封装和全局错误提示
- Docker/Nginx 前端生产构建配置

## 技术栈

| 分类 | 技术 |
|---|---|
| 后端语言 | Java 21 |
| 后端框架 | Spring Boot 3.5 |
| AI 接入 | Spring AI 1.1、ChatClient、EmbeddingModel |
| 安全认证 | Spring Security、JWT、Refresh Token |
| 数据访问 | MyBatis、Spring JDBC |
| 数据库 | PostgreSQL 17、PGVector |
| 数据库迁移 | Flyway |
| 文档解析 | Apache PDFBox、Java 文本处理 |
| 接口文档 | Springdoc OpenAPI / Swagger UI |
| 前端 | Vue 3、Vue Router、Pinia、Axios |
| 前端构建 | Vite |
| 部署准备 | Docker、Nginx |

## 系统架构

```mermaid
flowchart LR
    B[浏览器 Vue 3] -->|Axios / Fetch / SSE| N[Spring Boot API]
    N --> A[认证模块]
    N --> K[知识库模块]
    N --> R[RAG 模块]
    N --> I[模拟面试模块]
    A --> DB[(PostgreSQL)]
    K --> DB
    R --> DB
    I --> DB
    K --> E[Embedding 模型]
    R --> C[Chat 模型]
    I --> C
```

## RAG 核心流程

```text
上传 TXT/PDF
    ↓
文档解析
    ↓
TextChunk 分块
    ↓
Embedding 模型生成向量
    ↓
文本块和向量写入 PostgreSQL/PGVector

用户提问
    ↓
问题向量化
    ↓
按当前用户过滤并进行向量相似度检索
    ↓
相似度阈值过滤
    ↓
拼接上下文和 Prompt
    ↓
Chat 模型生成答案
    ↓
通过 SSE 增量返回前端
```

## 项目结构

```text
ai-interview-coach/
├── src/main/java/com/realproject/aicoach/
│   ├── ai/              # Chat、Embedding 和面试模型适配
│   ├── auth/            # 注册、登录、JWT、Refresh Token
│   ├── common/          # 通用响应、异常处理和 OpenAPI 配置
│   ├── knowledge/       # 文档上传、解析、分块、向量索引
│   ├── rag/             # 向量检索、上下文组装和 RAG 问答
│   └── interview/       # 模拟面试、追问、评价、历史统计
├── src/main/resources/
│   ├── db/migration/    # Flyway 数据库迁移脚本
│   └── application.yml  # 非敏感基础配置和环境变量引用
├── frontend/
│   ├── src/api/         # Axios、认证、知识库、RAG、面试接口
│   ├── src/stores/      # Pinia 状态管理
│   ├── src/router/      # 路由和登录守卫
│   ├── src/views/       # Vue 页面
│   ├── Dockerfile       # 前端多阶段构建
│   └── deploy/          # Nginx 配置
├── compose.yaml         # PostgreSQL + PGVector
├── pom.xml              # Maven 依赖
└── README.md
```

## 环境要求

- JDK 21
- Maven 3.9+，或使用项目自带的 `mvnw.cmd`
- Node.js 22+
- Docker Desktop（用于启动 PostgreSQL + PGVector）
- 可用的 Chat 模型 API
- 可用的 Embedding 模型 API，例如 BGE-M3

## 配置原则

项目不会在源码中保存真实密钥。请在本地按照配置示例准备环境变量或未提交的本地配置文件。

严禁提交以下内容：

- 大模型 API Key
- Embedding API Key
- PostgreSQL 密码
- JWT Secret
- Access Token / Refresh Token
- `.env` 和 `application-dev.yml`

前端只配置公开的 API 地址，例如：

```text
VITE_API_BASE_URL=/api
```

不要把后端模型密钥、数据库密码或 JWT Secret 写入 `VITE_` 开头的变量，因为它们会被打包进浏览器代码。

## 本地启动

### 1. 启动 PostgreSQL + PGVector

在项目根目录准备本地数据库环境变量后执行：

```powershell
docker compose up -d postgres
docker compose ps
```

确认容器健康后继续启动后端。

### 2. 启动 Spring Boot 后端

方式一：在 IDEA 中运行 `AiInterviewCoachApplication`。

方式二：使用 Maven Wrapper：

```powershell
./mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

OpenAPI 文档：

```text
http://localhost:8080/swagger-ui.html
```

### 3. 启动 Vue 前端

```powershell
cd frontend
npm ci
npm run dev
```

浏览器访问：

```text
http://localhost:5173
```

开发环境下，Vite 会把 `/api` 请求代理到 Spring Boot 后端。

## 前端生产构建

```powershell
cd frontend
npm ci
npm run check:js
npm run check:async
npm run build
```

构建产物位于 `frontend/dist/`。该目录可以由 Nginx 提供静态文件服务，已配置 Vue Router 页面回退、后端 API 反向代理和 SSE 流式响应支持。

## Docker 前端镜像

```powershell
cd frontend
docker build -t ai-interview-coach-frontend .
docker run --rm -p 8081:80 ai-interview-coach-frontend
```

访问：

```text
http://localhost:8081
```

真正部署到服务器时，需要根据后端容器名称或内网地址调整 `frontend/deploy/nginx.conf` 中的 `proxy_pass`。

## 推荐验收流程

1. 注册一个新用户并登录。
2. 上传 TXT 或 PDF 文档，确认文档状态和文本块数量正常。
3. 查询知识库，确认只能看到当前用户自己的文档。
4. 执行相似度检索，观察低于阈值的文本块是否被过滤。
5. 在 RAG 页面提问，确认答案与上传资料相关。
6. 观察 SSE 流式回答是否逐步显示。
7. 创建模拟面试，完成答题、追问和评价。
8. 修改密码，确认旧 Refresh Token 失效。
9. 停止后端，确认前端显示统一请求失败提示。
10. 恢复后端，确认页面可以继续使用。

## 项目学习文档

项目的阶段性学习文档已同步到飞书知识库，覆盖：

- Spring AI、ChatClient、Prompt、Chat Model 和 Embedding Model
- 文档解析、TextChunk、向量入库和 PGVector 检索
- RAG 阈值过滤、上下文组装和 SSE 异常处理
- JWT、Refresh Token、用户隔离和密码安全
- JavaScript、Vue、Axios、Pinia、路由守卫和前端工程化

## 已知限制与后续方向

- 当前前端 Token 使用 localStorage 保存，生产系统可以升级为 HttpOnly Cookie。
- RAG 流式 `fetch` 目前有独立的 Token 刷新边界，后续可以抽象统一的 Fetch 客户端。
- 当前仅完成 Docker/Nginx 部署准备，尚未绑定具体云服务器、域名和 HTTPS 证书。
- 后续可以增加 E2E 测试、限流、监控告警、模型调用成本统计和答案质量评估。

## 简历项目名称

**AI Interview Coach —— 基于 Spring AI 与 PGVector 的多用户 RAG 面试教练平台**

