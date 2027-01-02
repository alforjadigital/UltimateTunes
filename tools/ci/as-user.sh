#!/usr/bin/env bash
# SPDX-FileCopyrightText: 2026 UltimateTunes contributors
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Runs a command as the ordinary user of the CI image. The jobs run as root, who can read and write everything:
# the tests of unreadable files would be skipped or fail.
set -euo pipefail

[ "$(id -u)" = 0 ] || exec "$@"
root=$(cd "$(dirname "$0")/../.." && pwd)
chown -R node: "$root"
# The Android build adds the packages it misses to the SDK.
[ -z "${ANDROID_HOME:-}" ] || chown -R node: "$ANDROID_HOME"
# What setup-uv sets points to the home of root.
for name in "${!UV_@}"; do unset "$name"; done
# The tests make thousands of small databases, and the disk of the runners is slow: with eatmydata nothing waits
# until it is on the disk. What they check stays the same.
if command -v eatmydata > /dev/null; then set -- eatmydata "$@"; fi
exec runuser -u node -- env HOME=/home/node "$@"
