#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/classes build/output
sources=()
while IFS= read -r source; do sources+=("$source"); done < <(find src/main/java test-api tests -name '*.java' -print)
if command -v javac >/dev/null 2>&1; then
  javac -source 21 -target 21 -proc:none -d build/classes "${sources[@]}"
else
  java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21 -proc:none -d build/classes "${sources[@]}"
fi
java -Dos.name='Mac OS X' -cp build/classes TestFix mac
java -Dos.name=Linux -cp build/classes TestFix linux
python3 - <<'PY'
from pathlib import Path
import zipfile
out=Path('build/output/Mac-Iris-CrashFix-0.1.0.jar')
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
 z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\r\n\r\n')
 for p in Path('src/main/resources').glob('*'): z.write(p,p.name)
 for p in Path('build/classes/de/macirisfix').rglob('*.class'): z.write(p,p.relative_to(Path('build/classes')).as_posix())
assert zipfile.ZipFile(out).testzip() is None
print(out)
PY
