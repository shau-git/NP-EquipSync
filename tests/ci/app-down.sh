#!/bin/sh
# Stops and removes the app containers. Never fails the build.
docker compose -f tests/ci/docker-compose.ci.yml down --remove-orphans || true
docker rm -f ci-frontend ci-backend ci-pod || true

