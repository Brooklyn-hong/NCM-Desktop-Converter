#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ ! -d runtime ]; then
  mkdir runtime
  tar -xzf runtime.tar.gz -C runtime
fi
JAVA=$(find "$PWD/runtime" -type f -path '*/bin/java' -print | head -n 1)
if [ -z "$JAVA" ]; then
  echo "Java runtime was not found. Remove the runtime directory and try again." >&2
  exit 1
fi
exec "$JAVA" -cp "$PWD/DesktopApp.jar:$PWD/NCM2MP3-3.2.0.jar" DesktopApp
