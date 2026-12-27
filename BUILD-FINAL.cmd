@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Build-Final.ps1"
if errorlevel 1 (
  echo.
  echo Build stopped. Read the message above.
) else (
  echo.
  echo Copy the UFC Undisputed 3 APK shown on the SUCCESS line to your phone and install it.
)
pause
