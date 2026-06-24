@echo off
cd /d %~dp0
java -cp build/classes;lib/flatlaf-3.7.1.jar client.ModernGUIClient
pause
