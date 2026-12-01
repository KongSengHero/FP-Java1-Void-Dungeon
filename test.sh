#!/bin/sh
# Runs the feature test. Add a number to also run the balance bots, e.g.  ./test.sh 1000
cd "$(dirname "$0")"
mkdir -p out
javac -d out -sourcepath src test/FeatureTest.java test/BalanceTest.java || exit 1
java -cp out FeatureTest || exit 1
[ -n "$1" ] && java -cp out BalanceTest "$1"
exit 0
