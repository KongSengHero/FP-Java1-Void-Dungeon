@echo off
rem Compiles the game into out\ and starts it. Options are passed on, e.g.  run.bat --plain
rem src\ui\InstantKeys.java is optional: with it keys react instantly, without it you press Enter.
cd /d "%~dp0"
chcp 65001 >nul
if exist out rmdir /s /q out
mkdir out
set EXTRA=
if exist src\ui\InstantKeys.java set EXTRA=src\ui\InstantKeys.java
javac -encoding UTF-8 -d out -sourcepath src src\Main.java %EXTRA% && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main %*
pause
