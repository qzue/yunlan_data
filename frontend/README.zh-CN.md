# 云揽前端

云揽经营数据统计平台的 Vue 3 + TypeScript 前端。

```bash
pnpm install
pnpm dev
pnpm check
pnpm build
```

开发环境将 `/api` 代理到 `http://localhost:8080`；生产 Docker 镜像使用非 root Nginx
进程并监听 8080 端口。

界面基于 MIT 许可的 [Art Design Pro](https://github.com/Daymychen/art-design-pro) 二次开发，
原始许可证保留在 [LICENSE](LICENSE)。只有显式设置 `VITE_DEMO_MODE=true` 的演示镜像才展示
账号快捷选择，并且前端包中不会内置密码。
