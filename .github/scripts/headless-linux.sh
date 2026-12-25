#!/bin/bash
# Runs the command in a headless Wayland session (bare Mutter) with an accessibility bus:
#   dbus-run-session -- .github/scripts/headless-linux.sh <command...>
set -euo pipefail

export XDG_RUNTIME_DIR="${XDG_RUNTIME_DIR:-$(mktemp -d)}"
export XDG_SESSION_TYPE=wayland WAYLAND_DISPLAY=wayland-0 GDK_BACKEND=wayland
log="${RUNNER_TEMP:-/tmp}/mutter.log"

mutter --headless --wayland --no-x11 --virtual-monitor 1280x800 --wayland-display "$WAYLAND_DISPLAY" >"$log" 2>&1 &
trap 'kill $! 2>/dev/null || true' EXIT
for _ in $(seq 1 100); do
  [ -S "$XDG_RUNTIME_DIR/$WAYLAND_DISPLAY" ] && break
  sleep 0.1
done
[ -S "$XDG_RUNTIME_DIR/$WAYLAND_DISPLAY" ] || { cat "$log" >&2; exit 1; }

"$@"
