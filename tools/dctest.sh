#!/usr/bin/env bash
# Server smoke test: fresh world with the dctest datapack, waits for DCTEST_DONE and prints the DCTEST_* lines.
# Usage: JAVA_HOME=<jdk21> tools/dctest.sh
set -uo pipefail
cd "$(dirname "$0")/.."
WORLD=run/saves/DcTest

kill_dev_java() {
  powershell -NoProfile -Command "Get-CimInstance Win32_Process | Where-Object { (\$_.Name -match 'java') -and \$_.CommandLine -match 'datacenter' -and \$_.CommandLine -notmatch 'GradleDaemon' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }" || true
  sleep 3
}

mkdir -p run
rm -rf "$WORLD"
mkdir -p "$WORLD/datapacks"
cp -r tools/datapacks/dctest "$WORLD/datapacks/"
[ -f run/eula.txt ] || echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-name=saves/DcTest\ngamemode=creative\nspawn-protection=0\nserver-port=25598\ngenerate-structures=false\nspawn-monsters=false\n' > run/server.properties
./gradlew runServer > run/dctest.log 2>&1 &
end=$((SECONDS + 540))
until grep -q "DCTEST_DONE" run/dctest.log 2>/dev/null; do
  if (( SECONDS > end )); then echo "timeout"; break; fi
  if grep -qE "BUILD FAILED|Exception in server tick loop" run/dctest.log; then echo "server failed"; break; fi
  sleep 3
done
kill_dev_java
grep -oE "DCTEST_[A-Z0-9_]+" run/dctest.log | sort | uniq
grep -E "ERROR|Exception" run/dctest.log | grep -v "DCTEST" | head -20
