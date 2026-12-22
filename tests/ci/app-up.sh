#!/bin/sh
# Starts pod + backend + frontend and waits until both answer. Needs ENV_FILE and WORKSPACE set
# (withCredentials provides ENV_FILE). Run from the workspace root.
set -e
COMPOSE="docker compose -f tests/ci/docker-compose.e2e.yml"

# remove leftovers from an aborted build
$COMPOSE down --remove-orphans || true

# clear leftovers from an old project name
docker rm -f e2e-frontend e2e-backend e2e-pod || true   

# start the container
$COMPOSE up -d

# wait up to 8 minutes for both
for i in $(seq 1 96); do   # 96 tries x 5s = 8 minutes max

    # 1) Either container died? Show its logs and fail immediately,
    #    instead of waiting out the full timeout.
    for c in ci-backend ci-frontend; do
        if [ "$(docker inspect -f '{{.State.Running}}' $c)" != "true" ]; then
            echo "$c exited"; docker logs $c | tail -50; exit 1
        fi
    done

    # 2) Both servers answering (backend API docs + frontend home page)?
    #    Use 127.0.0.1, not localhost: busybox wget resolves localhost to IPv6 (::1)
    #    but Vite only listens on IPv4.
    if docker exec ci-pod wget -q -O /dev/null http://127.0.0.1:8081/v3/api-docs \
    && docker exec ci-pod wget -q -O /dev/null http://127.0.0.1:5175/; then
        echo "servers up"; break
    fi

    # 3) Last attempt and still not ready? Give up, print both logs, fail.
    [ "$i" -eq 96 ] && {
        echo "timeout"
        docker logs ci-backend  | tail -50
        docker logs ci-frontend | tail -50
        exit 1
    }

    sleep 5   # not ready yet: wait and try again
done