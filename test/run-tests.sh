#!/bin/sh
# Runs the balance test. Optional: number of games per plan and hero, for example  ./test/run-tests.sh 100
cd "$(dirname "$0")/.."
mkdir -p out/test && javac -encoding UTF-8 -d out/test -sourcepath "src:test" test/BalanceTest.java && java -cp out/test BalanceTest "$@"
