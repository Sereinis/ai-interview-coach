# 前端部署准备

## 本地构建

```powershell
npm ci
npm run build
```

## Docker 构建和运行

```powershell
docker build -t ai-interview-coach-web .
docker run --rm -p 5173:80 ai-interview-coach-web
```

浏览器访问 `http://localhost:5173`。

Nginx 会将 Vue Router 页面回退到 `index.html`，并把 `/api/` 转发到 Spring Boot。配置关闭了代理缓冲，以便 RAG SSE 流式响应及时到达浏览器。

生产环境不应把 API Key、数据库密码、JWT Secret 写进前端环境变量。前端环境变量会被打包进浏览器，任何用户都能查看。

