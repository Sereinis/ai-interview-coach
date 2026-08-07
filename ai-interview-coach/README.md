# AI Interview Coach

一个面向 Java 后端实习求职者的 AI 面试教练系统。项目采用 Spring Boot + Spring AI + PostgreSQL/PGVector + MyBatis + Vue 3 构建，覆盖用户认证、个人知识库、RAG 检索问答和模拟面试等完整链路。

## 项目功能

- 用户注册、登录、JWT Access Token 与 Refresh Token 自动刷新
- 修改个人资料、修改密码、主动退出和 Refresh Token 轮换
- 知识库文档上传、文本/PDF 解析、文本分块和向量入库
- 按用户隔离知识库数据，避免不同用户互相检索到文档
- 基于 PGVector 的相似度检索和阈值过滤
- 普通 AI 对话与基于知识库的 RAG 问答
- RAG SSE 流式回答，浏览器实时显示模型输出
- 模拟面试会话、题目生成、追问、回答评价、历史和统计
- Vue 前端工作台、统一 API 配置、全局错误 Toast、路由懒加载
- Docker/Nginx 前端生产构建配置

## 技术栈

### 后端

- Java 21
- Spring Boot 3.5
- Spring AI 1.1
- Spring Security + JWT
- MyBatis
- PostgreSQL + PGVector
- Flyway
- PDFBox
- Springdoc OpenAPI

### 前端

- Vue 3
- Vue Router
- Pinia
- Axios
- Vite
- Nginx

## 系统结构

```text
浏览器 Vue 3
   |
   | Axios / Fetch + JWT + SSE
   v
Spring Boot REST API
   |
   +-- auth       用户、JWT、Refresh Token
   +-- knowledge  文档上传、解析、分块、向量索引
   +-- rag        相似度检索、上下文组装、流式问答
   +-- interview  模拟面试、追问、评价、历史统计
   +-- ai         ChatClient、Embedding、面试模型适配
   |
   +-- PostgreSQL / PGVector
   +-- 外部大模型与 Embedding 服务
```

## 环境要求

- JDK 21
- Maven 3.9+，或使用项目自带 `mvnw.cmd`
- Node.js 22+
- PostgreSQL 17，并安装 pgvector；也可以使用项目提供的 Docker Compose
- 可用的 Chat 模型和 Embedding 模型 API

不要把 API Key、数据库密码或 JWT Secret 提交到 Git。后端敏感配置放在本地环境变量或未提交的配置文件中；前端只能配置公开的 `VITE_API_BASE_URL`。

## 启动 PostgreSQL + PGVector

在项目根目录准备本地环境变量后执行：

```powershell
docker compose up -d postgres
docker compose ps
```

确认 PostgreSQL 健康后，再在 IDEA 中启动 `AiInterviewCoachApplication`，或执行：

```powershell
./mvnw.cmd spring-boot:run
```

后端默认地址：`http://localhost:8080`

## 启动前端

```powershell
cd frontend
npm ci
npm run dev
```

浏览器访问：`http://localhost:5173`

Vite 会把 `/api` 请求代理到后端。若部署环境使用其他地址，复制 `frontend/.env.example` 为本地环境文件，并设置：

```text
VITE_API_BASE_URL=/api
```

## 推荐验收顺序

1. 注册一个新用户并登录。
2. 上传一份 TXT 或 PDF 文档，确认文档和文本块数量出现。
3. 使用知识库检索接口确认能返回相似文本块。
4. 在 RAG 页面提问，观察答案是否引用知识库内容，并验证 SSE 增量输出。
5. 创建模拟面试，完成回答、追问和评价。
6. 修改密码后确认旧 Refresh Token 失效，需要重新登录。
7. 停止后端，确认前端出现全局请求失败提示；恢复后端后再次操作。

OpenAPI 页面：`http://localhost:8080/swagger-ui.html`

## 前端 Docker 部署准备

```powershell
cd frontend
docker build -t ai-interview-coach-frontend .
docker run --rm -p 8081:80 ai-interview-coach-frontend
```

访问 `http://localhost:8081`。`frontend/deploy/nginx.conf` 已配置 Vue Router 回退、`/api/` 反向代理和 SSE 所需的关闭缓冲参数。真正部署时需要把 `proxy_pass` 的后端地址改为实际 Docker 服务名或内网地址。

## 项目学习文档

阶段文档已同步到飞书知识库，内容包括：

- Spring AI、ChatClient、Prompt 与 Embedding
- 文档解析、TextChunk、向量入库和 PGVector 检索
- RAG 阈值过滤、上下文组装和 SSE 异常处理
- JWT、Refresh Token、用户隔离和密码安全
- Vue、JavaScript、Axios、Pinia、路由守卫和前端工程化

## 当前限制与后续方向

- 当前前端 Token 存储方案为 localStorage，生产系统可进一步迁移到 HttpOnly Cookie。
- RAG 的流式 `fetch` 仍有独立的 Token 刷新边界，可抽象为统一 Fetch 客户端。
- Docker 配置已经准备好，但尚未绑定具体云服务器、域名和 HTTPS 证书。
- 后续可增加自动化端到端测试、监控日志和模型调用成本统计。

## 简历项目名称

AI Interview Coach —— 基于 Spring AI 与 PGVector 的多用户 RAG 面试教练平台

