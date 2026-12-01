@echo off
rem Compiles the game into out\ and starts it. Options are passed on, e.g.  run.bat --plain
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\Main.java && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main %*
pause
