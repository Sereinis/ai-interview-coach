# AI 求职知识库与面试教练

这是一个面向 Java 后端实习求职的学习型项目。目标不是复刻某个 GitHub 仓库，而是在参考优秀开源实现的基础上，用 4 周完成一个自己能够运行、演示、解释和继续迭代的后端 + AI 项目。

## 当前阶段

- 项目定位与范围设计
- GitHub 参考项目筛选
- 4 周开发与求职并行计划
- 后续将在 `docs/` 中持续沉淀需求、架构、源码拆解、技术笔记和面试材料

## 建议项目

项目暂定名：`AI 求职知识库与面试教练`

核心场景：

1. 用户上传简历、岗位描述、面试笔记或技术资料。
2. 系统解析文档、切分文本、生成向量并写入向量库。
3. 用户针对自己的资料进行带引用的问答。
4. 系统根据简历和岗位描述生成结构化面试题。
5. 用户提交回答后，系统按知识点、完整性和表达清晰度给出反馈。
6. 系统保存会话、题目、回答、评分和模型调用记录。

项目计划与选型详见：

- [项目选择与 GitHub 参考](docs/01-project-selection.md)
- [四周执行计划](docs/02-four-week-plan.md)
- [学习与文档协作规范](docs/03-learning-workflow.md)
- [飞书文档总导航](docs/feishu/00-index.md)

## 当前可运行功能

Spring Boot 项目位于 `ai-interview-coach/`，学习资料位于 `docs/`。

当前完成了第一个最小 AI 对话接口：

```http
POST /api/chat
Content-Type: application/json

{
  "message": "请用一句话解释 Spring Boot"
}
```

响应：

```json
{
  "content": "模型生成的回答"
}
```

## 本地运行

项目使用 JDK 21、Spring Boot 3.5.16 和 Spring AI 1.1.8。

PowerShell 中配置模型接口。APINebula 示例：

```powershell
cd .\ai-interview-coach
$env:JAVA_HOME="D:\codeTools"
$env:AI_API_KEY="你的 APINebula API Key"
$env:AI_BASE_URL="https://apinebula.ai"
$env:AI_COMPLETIONS_PATH="/v1/chat/completions"
$env:AI_MODEL="你在 APINebula 模型市场中看到的准确模型 ID"
.\mvnw.cmd spring-boot:run
```

切换到 DeepSeek 官方接口：

```powershell
cd .\ai-interview-coach
$env:AI_API_KEY="你的 DeepSeek API Key"
$env:AI_BASE_URL="https://api.deepseek.com"
$env:AI_COMPLETIONS_PATH="/v1/chat/completions"
$env:AI_MODEL="deepseek-chat"
.\mvnw.cmd spring-boot:run
```

另开一个 PowerShell 调用：

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/chat" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"message":"请用一句话解释 Spring Boot"}'
```

不要把真实 API Key 写进 `application.yml` 或提交到 Git。

## 验证

```powershell
cd .\ai-interview-coach
$env:JAVA_HOME="D:\codeTools"
.\mvnw.cmd test
```
