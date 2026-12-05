#!/usr/bin/env bash
# Multiplayer test (Windows + Git Bash): a dedicated dev server and a client that joins it as "Rui", who is not
# an operator. The dcmp datapack builds a network owned by "Dev" and, once Rui joins:
#  1. Rui clicks the terminal: refused (not a member)        -> MP_DENIED: screen none
#  2. /datacenter members ... add Rui, Rui clicks again: opens -> MP_MEMBER: screen TerminalScreen
#  3. Rui opens the Crypto Console (MP_CRYPTO: screen CryptoScreen); he may not empty Dev's wallet
#     (MPTEST_WALLET_REFUSED) but empties his own (MPTEST_WALLET_EMPTIED)
#  4. /datacenter members ... remove Rui, Rui clicks: refused -> MP_REMOVED: screen none
# Screenshots land in run/client-Rui/screenshots. Usage: JAVA_HOME=<jdk21> tools/mptest.sh
set -uo pipefail
cd "$(dirname "$0")/.."
WORLD=run/saves/MpTest
CLIENT=run/client-Rui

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
rm -rf "$WORLD" "$CLIENT/screenshots" "$CLIENT/logs"
mkdir -p "$WORLD/datapacks" "$CLIENT"
cp -r tools/datapacks/dcmp "$WORLD/datapacks/"
[ -f run/eula.txt ] || echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-name=saves/MpTest\ngamemode=creative\nspawn-protection=0\nserver-port=25600\ngenerate-structures=false\nspawn-monsters=false\nlevel-type=minecraft\\:flat\n' > run/server.properties
rm -f run/ops.json
printf 'version:3955\npauseOnLostFocus:false\nonboardAccessibility:false\ntutorialStep:none\nrenderDistance:6\nguiScale:3\nnarrator:0\nskipMultiplayerWarning:true\njoinedFirstServer:true\nsoundCategory_master:0.0\nmaxFps:60\n' > "$CLIENT/options.txt"

echo "== server"
(./gradlew runServer --console=plain > run/mp-server.log 2>&1 &)
wait_for run/mp-server.log "Done \(" 600 || { kill_dev_java; exit 1; }

echo "== client (Rui)"
(./gradlew runClient -PquickPlayServer=localhost:25600 -Pusername=Rui -Pshowcase --console=plain > run/mp-client.log 2>&1 &)
wait_for "$CLIENT/logs/latest.log" "SHOWCASE_DONE" 900
sleep 3
kill_dev_java

grep -oE "Showcase gui_mp_[a-z]+: screen [A-Za-z]+" "$CLIENT/logs/latest.log"
grep -E "MPTEST_[A-Z]+" run/mp-server.log | grep -oE "MPTEST_[A-Z_]+" | sort -u
ok=1
grep -q "gui_mp_denied: screen none" "$CLIENT/logs/latest.log" || ok=0
grep -q "gui_mp_member: screen TerminalScreen" "$CLIENT/logs/latest.log" || ok=0
grep -q "gui_mp_removed: screen none" "$CLIENT/logs/latest.log" || ok=0
grep -q "gui_mp_crypto: screen CryptoScreen" "$CLIENT/logs/latest.log" || ok=0
grep -q "MPTEST_WALLET_REFUSED" run/mp-server.log || ok=0
grep -q "MPTEST_WALLET_EMPTIED" run/mp-server.log || ok=0
if (( ok )); then echo "MPTEST PASS"; else echo "MPTEST FAIL"; exit 1; fi
