#!/bin/sh
set -eu

BASE_URL=${BASE_URL:-http://127.0.0.1:8081}
USERNAME=${SMOKE_USERNAME:-admin}
PASSWORD=${SMOKE_PASSWORD:?请通过 SMOKE_PASSWORD 提供烟测账号密码}
COOKIE_JAR=$(mktemp)
trap 'rm -f "$COOKIE_JAR"' EXIT

CSRF_BODY=$(curl --fail --silent --show-error -c "$COOKIE_JAR" "$BASE_URL/api/auth/csrf")
CSRF_TOKEN=$(printf '%s' "$CSRF_BODY" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
test -n "$CSRF_TOKEN"

curl --fail --silent --show-error -b "$COOKIE_JAR" -c "$COOKIE_JAR" \
  -H 'Content-Type: application/json' -H "X-XSRF-TOKEN: $CSRF_TOKEN" \
  --data "{\"username\":\"$USERNAME\",\"password\":\"$PASSWORD\"}" \
  "$BASE_URL/api/auth/login" | grep -q '"authenticated":true'

curl --fail --silent --show-error -b "$COOKIE_JAR" \
  "$BASE_URL/api/auth/userinfo" | grep -q '"code":200'

curl --fail --silent --show-error -b "$COOKIE_JAR" -c "$COOKIE_JAR" \
  -H "X-XSRF-TOKEN: $CSRF_TOKEN" -X POST "$BASE_URL/api/auth/logout" \
  | grep -q '"code":200'

STATUS=$(curl --silent --output /dev/null --write-out '%{http_code}' -b "$COOKIE_JAR" \
  "$BASE_URL/api/auth/userinfo")
test "$STATUS" = "401"
echo "auth_smoke=ok base_url=$BASE_URL user=$USERNAME"
