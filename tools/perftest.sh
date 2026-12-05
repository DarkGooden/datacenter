#!/usr/bin/env bash
# Performance test: fresh world with the dcperf datapack. /tick sprint measures ms per tick on the bare world, then
# with 128 racks (1024 servers) running, items flowing and a big crafting job. Prints both results.
# Usage: JAVA_HOME=<jdk21> tools/perftest.sh
set -uo pipefail
cd "$(dirname "$0")/.."
WORLD=run/saves/DcPerf

kill_dev_java() {
  powershell -NoProfile -Command "Get-CimInstance Win32_Process | Where-Object { (\$_.Name -match 'java') -and \$_.CommandLine -match 'datacenter' -and \$_.CommandLine -notmatch 'GradleDaemon' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }" || true
  sleep 3
}

mkdir -p run
rm -rf "$WORLD"
mkdir -p "$WORLD/datapacks"
cp -r tools/datapacks/dcperf "$WORLD/datapacks/"
[ -f run/eula.txt ] || echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-name=saves/DcPerf\ngamemode=creative\nspawn-protection=0\nserver-port=25598\ngenerate-structures=false\nspawn-monsters=false\nfunction-permission-level=4\n' > run/server.properties
./gradlew runServer > run/perftest.log 2>&1 &
end=$((SECONDS + 900))
until grep -q "DCPERF_DONE" run/perftest.log 2>/dev/null; do
  if (( SECONDS > end )); then echo "timeout"; break; fi
  if grep -qE "BUILD FAILED|Exception in server tick loop" run/perftest.log; then echo "server failed"; break; fi
  sleep 3
done
kill_dev_java
grep -E "DCPERF_|Sprint completed|ms per tick|Can't keep up" run/perftest.log | sed 's/^.*\]: //'
grep -E "ERROR|Exception" run/perftest.log | head -10
