#!/usr/bin/env sh
set -eu

file_env() {
  var="$1"
  file_var="${var}_FILE"
  eval file_path="\${$file_var:-}"
  if [ -n "$file_path" ] && [ -f "$file_path" ]; then
    value="$(cat "$file_path")"
    export "$var=$value"
  fi
}

file_env DB_PASSWORD
file_env JWT_SECRET

exec java -XX:MaxRAMPercentage=75 -XX:+UseG1GC -jar /app/app.jar
