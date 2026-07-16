# Security Policy

## Supported version

Security fixes are applied to the latest commit on the default branch.

## Reporting a vulnerability

Please do not disclose exploitable vulnerabilities in a public issue. Use GitHub's private
security advisory feature for this repository and include affected versions, reproduction steps,
impact, and any proposed mitigation. Maintainers should acknowledge a report within 3 business
days and provide a remediation plan after triage.

## Production requirements

- Never deploy with `docker-compose.demo.yml`, `docker-compose.demo.env`, or `sql/10_demo_data.sql`.
- Set unique high-entropy values for `MYSQL_ROOT_PASSWORD`, `DB_PASSWORD`, and `JWT_SECRET`.
- Remove `BOOTSTRAP_ADMIN_PASSWORD` immediately after the first administrator is created.
- Keep `AUTH_COOKIE_SECURE=true`; authentication uses an HttpOnly cookie and unsafe requests require
  the `X-XSRF-TOKEN` header. Do not weaken these controls to support an HTTP production endpoint.
- Terminate TLS at a trusted ingress or reverse proxy and restrict direct access to backend,
  database, Redis, Actuator metrics, and management ports.
- Use a dedicated database account, encrypted backups, centralized audit logs, vulnerability
  scanning, and a tested incident-response process.

The sample credentials are public and are intended only for isolated local demonstrations.
