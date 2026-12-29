#!/usr/bin/env bash
set -e
cd "$(dirname "$(readlink -f "$0")")"
if ! command -v java >/dev/null 2>&1; then
  echo "Java was not found. Install a Java 17 or newer runtime, then try again."
  echo "On Ubuntu/Debian: sudo apt install openjdk-17-jre"
  echo "On Arch Linux:   sudo pacman -S jre17-openjdk"
  exit 1
fi
exec java -jar "$(dirname "$(readlink -f "$0")")/PolynomialEvaluator.jar"
