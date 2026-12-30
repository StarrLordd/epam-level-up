#!/usr/bin/env bash
set -euo pipefail
image=$1
docker image inspect "$image" >/dev/null
command -v curl >/dev/null
old=$(docker ps -aq --filter 'name=^/orders$')
new=''
rollback() {
  if [[ -n "$new" ]]; then docker rm -f "$new"; fi
  if [[ -n "$old" ]]; then
    docker rename "$old" orders
    docker start "$old"
  fi
}
if [[ -n "$old" ]]; then
  docker rename "$old" "orders-$old"
fi
trap rollback EXIT
if [[ -n "$old" ]]; then docker stop "$old"; fi
new=$(docker create --name orders --restart unless-stopped -p 8081:8081 "$image")
docker start "$new"
curl -fsS --retry 12 --retry-delay 3 --retry-all-errors --max-time 5 http://127.0.0.1:8081/payments/
trap - EXIT
if [[ -n "$old" ]]; then docker rm "$old"; fi
