#!/bin/sh
set -eu

PROJECT_DIR=${PROJECT_DIR:-$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)}
BACKUP_DIR=${BACKUP_DIR:-$PROJECT_DIR/backups/mysql}
RETENTION_DAYS=${RETENTION_DAYS:-14}
STAMP=$(date -u +%Y%m%dT%H%M%SZ)
PLAIN_TARGET="$BACKUP_DIR/yunlan-$STAMP.sql.gz"

mkdir -p "$BACKUP_DIR"
cd "$PROJECT_DIR"
if [ -n "${AGE_RECIPIENT:-}" ]; then
  command -v age >/dev/null 2>&1 || { echo "设置 AGE_RECIPIENT 时必须安装 age" >&2; exit 1; }
  TARGET="$PLAIN_TARGET.age"
  docker compose exec -T mysql sh -c \
    'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump -uroot --single-transaction --routines --triggers --events --set-gtid-purged=OFF yunlan' \
    | gzip -9 | age -r "$AGE_RECIPIENT" -o "$TARGET"
else
  TARGET="$PLAIN_TARGET"
  echo "警告：未设置 AGE_RECIPIENT，备份未加密，仅适合受保护的本地开发环境" >&2
  docker compose exec -T mysql sh -c \
    'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump -uroot --single-transaction --routines --triggers --events --set-gtid-purged=OFF yunlan' \
    | gzip -9 > "$TARGET"
  gzip -t "$TARGET"
fi
find "$BACKUP_DIR" -type f \( -name 'yunlan-*.sql.gz' -o -name 'yunlan-*.sql.gz.age' \) \
  -mtime "+$RETENTION_DAYS" -delete
echo "backup=$TARGET"
