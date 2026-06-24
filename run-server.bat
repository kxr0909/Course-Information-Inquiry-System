@echo off
cd /d %~dp0
java -cp build/classes server.MultiThreadedServer
pause
