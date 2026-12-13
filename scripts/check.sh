#!/usr/bin/env bash
# Fast compile check without Gradle (safe to run several at once).
# Usage: scripts/check.sh [path-filter-regex]   e.g. scripts/check.sh 'iceandfire/(item|recipe)/'
# Prints errors (optionally only those in files matching the filter) and a summary.
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CP_FILE="${ICEANDFIRE_CP:-$ROOT/scripts/.classpath}"
[ -f "$CP_FILE" ] || CP_FILE=/home/user/ice_and_fire-fabric/scripts/.classpath
JAVAC=/usr/lib/jvm/java-25-openjdk-amd64/bin/javac
OUT="$(mktemp -d)"
LOG="$OUT/javac.log"
find "$ROOT/src/main/java" -name '*.java' > "$OUT/sources.txt"
"$JAVAC" -J-Xmx2g -nowarn -proc:none -encoding UTF-8 --release 25 -Xmaxerrs 100000 -Xdiags:verbose \
  -cp "$(cat "$CP_FILE")" -d "$OUT/classes" @"$OUT/sources.txt" > "$LOG" 2>&1
STATUS=$?
FILTER="${1:-}"
python3 - "$LOG" "$FILTER" "$ROOT" <<'PY'
import re, sys
log, flt, root = sys.argv[1], sys.argv[2], sys.argv[3]
blocks, cur = [], None
for line in open(log, errors='replace'):
    if re.match(r'^/.*\.java:\d+: error:', line):
        cur = [line]; blocks.append(cur)
    elif cur is not None and not re.match(r'^\d+ errors?$', line.strip()):
        cur.append(line)
sel = [b for b in blocks if not flt or re.search(flt, b[0])]
for b in sel:
    sys.stdout.write(''.join(b).replace(root + '/src/main/java/com/github/alexthe666/', ''))
files = {b[0].split(':')[0] for b in sel}
print(f"== {len(sel)} errors in {len(files)} files (total {len(blocks)} errors in project)")
PY
rm -rf "$OUT"
exit $STATUS
