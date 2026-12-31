#!/usr/bin/env bash
set -euo pipefail
: "${GITHUB_SHA:?}"
for service in backend nginx; do
  file=Dockerfile
  if [[ $service == nginx ]]; then file=nginx/Dockerfile; fi
  args=(--load --file "$file" --tag "lab/$service:$GITHUB_SHA")
  if [[ $service == backend ]]; then args+=(--build-arg "VERSION=$GITHUB_SHA"); fi
  for mode in cold warm; do
    flags=()
    if [[ $mode == cold ]]; then flags+=(--no-cache); fi
    start=$(date +%s%N)
    docker buildx build "${args[@]}" "${flags[@]}" .
    elapsed=$(( ($(date +%s%N) - start) / 1000000 ))
    echo "$service $mode ${elapsed}ms"
    if [[ $mode == cold ]]; then cold=$elapsed; fi
  done
  awk -v old="$cold" -v new="$elapsed" 'BEGIN {printf "Change: %+.2f%%\n",100*(new-old)/old}'
done
docker image inspect --format '{{.Id}}' "lab/backend:$GITHUB_SHA" "lab/nginx:$GITHUB_SHA" | tee image-ids
docker save "lab/backend:$GITHUB_SHA" "lab/nginx:$GITHUB_SHA" -o images.tar
