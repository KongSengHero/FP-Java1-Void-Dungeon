#!/bin/sh
# Compiles the game into out/ and starts it. Options are passed on, e.g.  ./run.sh --plain
# src/ui/InstantKeys.java is optional: with it keys react instantly, without it you press Enter.
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
EXTRA=""
[ -f src/ui/InstantKeys.java ] && EXTRA="src/ui/InstantKeys.java"
javac -encoding UTF-8 -d out -sourcepath src src/Main.java $EXTRA && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main "$@"
