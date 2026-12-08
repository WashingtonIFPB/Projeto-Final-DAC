#!/usr/bin/env bash
# Constrói as 3 imagens da I1. Rode na raiz do repositório.
set -e
docker build -t dac-db:i1      ./db
docker build -t dac-manager:i1 ./charge-manager
docker build -t dac-proxy:i1   ./charge-proxy
