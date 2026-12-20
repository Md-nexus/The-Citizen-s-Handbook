#!/usr/bin/env bash
# Runs the validator checks and unit tests.
#
# `dart test` generates a Dart source file that embeds the package path inside a
# single-quoted string without escaping it. A checkout path that contains an
# apostrophe (for example "The Citizen's Handbook") therefore breaks the test
# runner. When that happens, this script runs the tests from a temporary copy at
# an apostrophe-free path. Everywhere else (including CI) it runs in place.
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd -P)"
repo="$(cd "$here/../.." && pwd -P)"

run() { # $1 = package dir
  (cd "$1" && dart pub get >/dev/null && dart analyze && dart run bin/validate.dart && dart test)
}

if [[ "$here" == *"'"* ]]; then
  tmp="$(mktemp -d)"
  trap 'rm -rf "$tmp"' EXIT
  mkdir -p "$tmp/tools"
  cp -R "$repo/legal-data" "$tmp/legal-data"
  cp -R "$repo/tools/legal_data_validator" "$tmp/tools/legal_data_validator"
  rm -rf "$tmp/tools/legal_data_validator/.dart_tool"
  echo "Path contains an apostrophe; running from a temporary copy: $tmp"
  run "$tmp/tools/legal_data_validator"
else
  run "$here"
fi
