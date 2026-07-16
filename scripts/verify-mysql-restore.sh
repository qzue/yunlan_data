#!/bin/sh
set -eu

if [ "$#" -ne 1 ]; then
  echo "用法: $0 backups/mysql/yunlan-YYYYmmddTHHMMSSZ.sql.gz" >&2
  exit 2
fi

PROJECT_DIR=${PROJECT_DIR:-$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)}
BACKUP_FILE=$1
VERIFY_DB="yunlan_restore_verify_$(date +%s)"

case "$BACKUP_FILE" in
  *.age)
    : "${AGE_IDENTITY_FILE:?验证加密备份必须设置 AGE_IDENTITY_FILE}"
    command -v age >/dev/null 2>&1 || { echo "缺少 age 命令" >&2; exit 1; }
    age -d -i "$AGE_IDENTITY_FILE" "$BACKUP_FILE" | gzip -t
    ;;
  *) gzip -t "$BACKUP_FILE" ;;
esac
cd "$PROJECT_DIR"
docker compose exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot -e "CREATE DATABASE `'$VERIFY_DB'` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"'
trap 'docker compose exec -T mysql sh -c '\''MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot -e "DROP DATABASE IF EXISTS `'$VERIFY_DB'`"'\'' >/dev/null 2>&1 || true' EXIT
if echo "$BACKUP_FILE" | grep -q '\.age$'; then
  age -d -i "$AGE_IDENTITY_FILE" "$BACKUP_FILE" | gzip -dc
else
  gzip -dc "$BACKUP_FILE"
fi | docker compose exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot '$VERIFY_DB
TABLE_COUNT=$(docker compose exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot -Nse "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='\''"'$VERIFY_DB'"'\''"')
test "$TABLE_COUNT" -ge 60
echo "restore_verified database=$VERIFY_DB tables=$TABLE_COUNT"
