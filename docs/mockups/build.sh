#!/usr/bin/env bash
# Builds self-contained mockup pages: replaces {{img:name}} placeholders in *.src.html with
# downscaled, base64-inlined sprites from app/src/main/res/drawable-nodpi.
# Usage: bash docs/mockups/build.sh   [file.src.html ...]   (from the repo root)
set -euo pipefail
cd "$(dirname "$0")/../.."
RES=app/src/main/res/drawable-nodpi
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
[ $# -gt 0 ] || set -- docs/mockups/*.src.html
for src in "$@"; do
  out="${src%.src.html}.html"
  cp "$src" "$out"
  for name in $(grep -o '{{img:[a-z_]*}}' "$src" | sort -u | sed 's/{{img:\(.*\)}}/\1/'); do
    file=$(ls "$RES/$name".* | head -1)
    ffmpeg -v error -y -i "$file" -vf "scale=256:-1" -c:v libwebp -quality 80 "$TMP/$name.webp"
    b64=$(base64 -w0 "$TMP/$name.webp")
    sed -i "s#{{img:$name}}#data:image/webp;base64,$b64#g" "$out"
  done
  echo "built $out"
done
