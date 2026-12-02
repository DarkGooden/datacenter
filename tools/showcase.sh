#!/usr/bin/env bash
# Regenerates the wiki screenshots automatically (Windows + Git Bash).
#  1. creates a fresh world "Datacenter" with the dcshow datapack (via the dev server)
#  2. opens the dev client straight into it with -Pshowcase, which takes the screenshots itself
#  3. copies them to docs/wiki/images/screenshots
# Usage: JAVA_HOME=<jdk21> tools/showcase.sh
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT=$(pwd)
WORLD=run/saves/Datacenter

kill_dev_java() {
  powershell -NoProfile -Command "Get-CimInstance Win32_Process | Where-Object { (\$_.Name -match 'java') -and \$_.CommandLine -match 'datacenter' -and \$_.CommandLine -notmatch 'GradleDaemon' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }" || true
  sleep 3
}

wait_for() { # file pattern timeout
  local end=$((SECONDS + $3))
  until grep -qE "$2" "$1" 2>/dev/null; do
    if (( SECONDS > end )); then echo "timeout waiting for '$2' in $1"; return 1; fi
    sleep 2
  done
}

mkdir -p run
rm -rf "$WORLD" run/screenshots
mkdir -p "$WORLD/datapacks"
cp -r tools/datapacks/dcshow "$WORLD/datapacks/"
[ -f run/eula.txt ] || echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-name=saves/Datacenter\ngamemode=creative\nspawn-protection=0\nserver-port=25599\ngenerate-structures=false\nspawn-monsters=false\n' > run/server.properties
printf 'version:3955\npauseOnLostFocus:false\nonboardAccessibility:false\ntutorialStep:none\nrenderDistance:8\nsimulationDistance:8\nguiScale:3\nnarrator:0\nskipMultiplayerWarning:true\njoinedFirstServer:true\nsoundCategory_master:0.0\nmaxFps:60\n' > run/options.txt

echo "== generating world"
(./gradlew runServer --console=plain > run/server-gen.log 2>&1 &)
wait_for run/server-gen.log "Done \(" 600
sleep 5
kill_dev_java
rm -f "$WORLD/session.lock" run/logs/latest.log

echo "== capturing"
(./gradlew runClient -PquickPlay=Datacenter -Pshowcase -Pjade --console=plain > run/client.log 2>&1 &)
wait_for run/logs/latest.log "SHOWCASE_DONE" 900
sleep 3
kill_dev_java

mkdir -p docs/wiki/images/screenshots
cp run/screenshots/*.png docs/wiki/images/screenshots/
ls -1 docs/wiki/images/screenshots
