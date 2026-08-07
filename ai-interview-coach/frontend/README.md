# AI Interview Coach Web

AI Interview Coach 的 Vue 3 前端工程。本阶段完成注册、登录、JWT 自动携带、Access Token 自动刷新、路由守卫、个人资料与退出登录。

## 本地启动

先在 IDEA 中启动 Spring Boot 后端，确认后端监听 `http://localhost:8080`。

然后在本目录执行：

```powershell
npm install
npm run dev
```

浏览器访问：

```text
http://localhost:5173
```

Vite 会把 `/api` 请求代理到 `http://localhost:8080`，本地开发无需额外配置 CORS。

## 生产构建

```powershell
npm run build
```

构建产物位于 `dist/`，该目录已被 Git 忽略。

## 主要目录

```text
src/
├─ api/       HTTP 客户端和认证接口
├─ router/    页面路由与登录守卫
├─ stores/    Pinia 认证状态
├─ styles/    全局样式
├─ utils/     Token 存储与错误解析
└─ views/     登录、注册、工作台和个人资料页面
```

## 当前认证策略

- Access Token 和 Refresh Token 保存在浏览器 `localStorage`。
- Axios 请求拦截器自动添加 `Authorization: Bearer <token>`。
- 接口返回 401 时，只发起一次 Refresh Token 轮换，随后重试原请求。
- 刷新失败时清理本地会话并返回登录页。
- 修改密码后后端会撤销所有 Refresh Token，前端同步退出。

`localStorage` 方案适合当前前后端分离的学习项目，但需要严格防范 XSS。若后端以后支持 HttpOnly Cookie，可再升级 Refresh Token 的存储方式。
