# Yunlan frontend

Vue 3 + TypeScript frontend for the Yunlan business analytics platform.

```bash
pnpm install
pnpm dev
pnpm check
pnpm build
```

Development requests under `/api` are proxied to `http://localhost:8080`. Production Docker
images serve the application through a non-root Nginx process on port 8080.

The UI is derived from [Art Design Pro](https://github.com/Daymychen/art-design-pro), licensed
under MIT. The original license is retained in [LICENSE](LICENSE).

Demo account shortcuts are enabled only when the image is explicitly built with
`VITE_DEMO_MODE=true`; passwords are never embedded in the frontend bundle.
