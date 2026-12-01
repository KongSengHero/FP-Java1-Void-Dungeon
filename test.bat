@echo off
rem Runs the feature test. Add a number to also run the balance bots, e.g.  test.bat 1000
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src test\FeatureTest.java test\BalanceTest.java || goto end
java -cp out FeatureTest || goto end
if not "%1"=="" java -cp out BalanceTest %1
:end
pause
