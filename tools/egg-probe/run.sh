#!/bin/bash
# EcoEgg の実機検証。使い捨てのサーバーを作り、旧卵の孵化・往復・イベント・再起動後を確かめる
# 必要な環境変数(Windows の Git Bash では C:/... の形で書く):
#   JDK      JDK のフォルダ          SERVER  Paper の jar
#   API      paper-api の jar        LIBS    API の依存 jar(; 区切り。adventure, guava など)
#   FRAMEWORK EcoFramework の jar    ECOEGG  検証する EcoEgg の jar
#   WORK     作業フォルダ(中身は消える)  EULA=true (Minecraft の EULA に同意する人だけ)
set -u; H="$(cd "$(dirname "$0")" && (pwd -W 2>/dev/null || pwd))"
for v in JDK SERVER API LIBS FRAMEWORK ECOEGG WORK; do [ -n "${!v:-}" ] || { echo "$v を設定してください"; exit 1; }; done
[ "${EULA:-}" = true ] || { echo "EULA=true を設定してください"; exit 1; }
rm -rf "$WORK/classes"; mkdir -p "$WORK/classes"
"$JDK/bin/javac" -encoding UTF-8 -nowarn -d "$WORK/classes" -cp "$API;$LIBS;$FRAMEWORK;$ECOEGG" "$H/src/probe/Probe.java" || exit 1
cp "$H/src/plugin.yml" "$WORK/classes/"; "$JDK/bin/jar" cf "$WORK/probe.jar" -C "$WORK/classes" .
phase() { # phase <サーバー> <検証の種類>
  D="$WORK/$1"; mkdir -p "$D/plugins/EcoEgg" "$WORK/out-$1"
  cp "$FRAMEWORK" "$D/plugins/EcoFramework.jar"; cp "$ECOEGG" "$D/plugins/EcoEgg.jar"; cp "$WORK/probe.jar" "$D/plugins/EggProbe.jar"; echo eula=true > "$D/eula.txt"
  [ -f "$D/server.properties" ] || printf 'server-ip=127.0.0.1\nserver-port=%s\nonline-mode=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\nview-distance=4\nsimulation-distance=4\nmax-tick-time=-1\npause-when-empty-seconds=-1\nspawn-monsters=false\nspawn-animals=false\nspawn-npcs=false\ngenerate-structures=false\n' $((25600 + RANDOM % 200)) > "$D/server.properties"
  # 検証は1回の処理が長いので、応答なしの監視(既定60秒)で止められないようにする
  [ -f "$D/spigot.yml" ] || printf 'settings:\n  timeout-time: 600\n' > "$D/spigot.yml"
  (cd "$D" && timeout 110 "$JDK/bin/java" -Xmx2G -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dprobe.dir="$WORK/out-$1" -Dprobe.phase=$2 -Dprobe.out=result -jar "$SERVER" --nogui < /dev/null > "$WORK/out-$1/$2.server.log" 2>&1)
  grep -q "PROBE-DONE $2" "$WORK/out-$1/$2.server.log" || echo "NG: $1/$2 が最後まで動いていない → $WORK/out-$1/$2.server.log" | tee -a "$WORK/ng.txt"
}
: > "$WORK/ng.txt"; mkdir -p "$WORK/old/plugins/EcoEgg" "$WORK/out-old"; cp "$H/fixtures/"*.yml "$WORK/old/plugins/EcoEgg/"; cp "$H/fixtures/index.txt" "$WORK/out-old/"
(phase old hatch; phase old recheck) & (phase new native; phase new recheck) & (phase event listen; phase event exp; phase event kill) & (phase rules rules) & (phase ages ages) & wait
for f in old/result-hatch new/result-native; do echo "== $f 成功 $(grep -c '^HATCH .*ok' "$WORK/out-$f.txt") 件"; grep -E 'CANCEL|FAIL|FATAL' "$WORK/out-$f.txt" | cut -c1-250; done
echo "== 旧卵: 1.20.4 の孵化結果との違い"; python -X utf8 -I "$H/compare.py" "$WORK/out-old/result-hatch.txt" "$H/fixtures/expected-1.20.4.txt" 3
echo "== 新しい卵: 往復での違い"; python -X utf8 -I "$H/compare.py" "$WORK/out-new/result-native.txt"
echo "== 再起動後の村人"; grep -h RECHECK "$WORK/out-old/result-recheck.txt" "$WORK/out-new/result-recheck.txt" | cut -c1-600
echo "== イベントと装備"; cat "$WORK/out-event/result-listen.txt"; grep DROPS "$WORK/out-event/result-exp.txt"; echo "== 引き継いだ装備が、倒したときに落ちないか"; grep KILL "$WORK/out-event/result-kill.txt"; echo "== 卵化と孵化の決まり"; grep -hvE "^RULE OK" "$WORK/out-ages/result-ages.txt" "$WORK/out-rules/result-rules.txt"
# 終了コード: 途中で止まった・失敗した検証が1つでもあれば 1
BAD=0; [ -s "$WORK/ng.txt" ] && BAD=1
grep -qE 'CANCEL|FAIL|FATAL' "$WORK/out-old/result-hatch.txt" "$WORK/out-new/result-native.txt" && BAD=1
grep -qE 'FATAL|^RULE NG' "$WORK"/out-*/result-*.txt && { BAD=1; grep -hE 'FATAL' "$WORK"/out-*/result-*.txt; }
grep -q "^KILL-RESULT 問題のある種類=0" "$WORK/out-event/result-kill.txt" || { BAD=1; echo "NG: 装備を落とす種類がある、または kill が最後まで動いていない"; }
[ $BAD = 0 ] && echo "== 判定: 失敗なし" || echo "== 判定: 失敗あり"; exit $BAD
