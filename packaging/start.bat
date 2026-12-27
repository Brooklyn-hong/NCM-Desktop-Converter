@echo off
cd /d "%~dp0"
start "" "%~dp0runtime\bin\javaw.exe" -cp "%~dp0DesktopApp.jar;%~dp0NCM2MP3-3.2.0.jar" DesktopApp
