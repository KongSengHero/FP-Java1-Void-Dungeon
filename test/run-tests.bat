@echo off
rem Runs the balance test. Optional: number of games per plan and hero, for example  test\run-tests.bat 100
cd /d "%~dp0.."
chcp 65001 >nul
if not exist out\test mkdir out\test
javac -encoding UTF-8 -d out\test -sourcepath src;test test\BalanceTest.java && java -cp out\test BalanceTest %*
pause
