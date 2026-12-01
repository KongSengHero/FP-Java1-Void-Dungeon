#!/bin/sh
# Compiles the game into out/ and starts it. Options are passed on, e.g.  ./run.sh --plain
cd "$(dirname "$0")"
mkdir -p out && javac -encoding UTF-8 -d out -sourcepath src src/Main.java && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main "$@"
