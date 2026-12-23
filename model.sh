#!/bin/bash
set -euo pipefail
target=app/src/main/assets/qwen.litertlm
curl --fail --location --retry 3 --retry-all-errors -o "$target.part" https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/Qwen3-0.6B.litertlm
echo "c5f39b4191926786c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108  $target.part" | sha256sum -c -
mv "$target.part" "$target"
