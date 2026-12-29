#!/usr/bin/env bash
# ------------------------------------------------------------------
#  Polynomial Expression Evaluator - Linux launcher
#  Double-click (Run / Run in Terminal) or run:  ./Run_PolynomialEvaluator.sh
#
#  This file can live ANYWHERE inside the project folder. It looks for
#  the project root (the folder containing src/Main.java and errorhandling/)
#  by walking up from its own location, so it keeps working after moving.
# ------------------------------------------------------------------

SELF="$(readlink -f "${BASH_SOURCE[0]}")"
SCRIPT_DIR="$(dirname "$SELF")"

# If started by a double-click (no terminal attached), reopen inside a terminal.
if [ ! -t 0 ] || [ ! -t 1 ]; then
    for term in x-terminal-emulator gnome-terminal konsole xfce4-terminal mate-terminal lxterminal xterm; do
        if command -v "$term" >/dev/null 2>&1; then
            case "$term" in
                gnome-terminal)               exec "$term" -- bash "$SELF" ;;
                xfce4-terminal|mate-terminal) exec "$term" -x bash "$SELF" ;;
                *)                            exec "$term" -e bash "$SELF" ;;
            esac
        fi
    done
    exit 1   # no terminal emulator found
fi

pause_and_exit() {
    echo
    read -r -p "Press Enter to close..." _
    exit "${1:-0}"
}

is_root() { [ -f "$1/src/Main.java" ] && [ -d "$1/errorhandling" ]; }

# 1) Walk up from the script's folder
ROOT=""
dir="$SCRIPT_DIR"
while true; do
    if is_root "$dir"; then ROOT="$dir"; break; fi
    [ "$dir" = "/" ] && break
    dir="$(dirname "$dir")"
done

# 2) Fallback: search below the script's folder
if [ -z "$ROOT" ]; then
    found="$(find "$SCRIPT_DIR" -maxdepth 5 -type f -path '*/src/Main.java' 2>/dev/null | head -n 1)"
    if [ -n "$found" ]; then
        candidate="$(dirname "$(dirname "$found")")"
        is_root "$candidate" && ROOT="$candidate"
    fi
fi

if [ -z "$ROOT" ]; then
    echo "ERROR: Could not find the project (src/Main.java + errorhandling/)."
    echo "Keep this script inside the project folder."
    pause_and_exit 1
fi

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "ERROR: Java JDK not found (javac/java)."
    echo "Install it, e.g.:  sudo apt install default-jdk"
    pause_and_exit 1
fi

cd "$ROOT" || pause_and_exit 1
echo "Project folder: $ROOT"
echo "Compiling..."
rm -rf build && mkdir -p build

# -sourcepath lets javac find every dependency (src/* and errorhandling/*) automatically
if ! javac -encoding UTF-8 -d build -sourcepath "src:." src/Main.java; then
    echo
    echo "Compilation failed."
    pause_and_exit 1
fi

echo "Running..."
echo "------------------------------------------------------------"
java -cp build Main
status=$?
echo "------------------------------------------------------------"
pause_and_exit "$status"
