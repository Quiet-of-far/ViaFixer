#!/usr/bin/env bash
set -euo pipefail

if (( $# != 2 )); then
    echo "Usage: $0 /path/to/ViaVersion-5.12.2.jar /path/to/sponge-mixin.jar" >&2
    exit 2
fi

project_dir=$(cd -- "$(dirname -- "$0")" && pwd)
classes=$(mktemp -d)
trap 'rm -rf -- "$classes"' EXIT
mapfile -d '' -t sources < <(find "$project_dir/src" -type f -name '*.java' -print0)

javac --release 21 -proc:none -cp "$1:$2" -d "$classes" "${sources[@]}"
mkdir -p "$project_dir/build"
jar --create --file "$project_dir/build/ViaFixer-1.0.0+mc1.21.6.jar" \
    -C "$classes" . -C "$project_dir/resources" . -C "$project_dir" LICENSE
