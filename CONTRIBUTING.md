# Contributing

## Development workflow

1. Create a focused branch from the latest default branch.
2. Do not commit secrets, production exports, customer data, generated artifacts, or local runtime
   environment files. The tracked `frontend/.env*` files contain public Vite build defaults only and
   must never contain credentials because `VITE_*` values are exposed to browsers.
3. Add or update tests with every behavior change.
4. Use the repository-pinned pnpm 10.32.1 through Corepack, then run
   `./mvnw --batch-mode verify` in `backend/` and `pnpm check` in `frontend/`.
5. For schema changes, add a new immutable Flyway migration; never modify a migration already released.
6. Open a pull request describing behavior, security impact, migration impact, and rollback steps.

Commits should be small, reviewable, and use conventional commit prefixes such as `feat:`, `fix:`,
`test:`, `docs:`, and `chore:`.
