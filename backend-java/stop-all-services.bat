@echo off
REM ============================================================
REM Smart Document Scanner - Stop All Services
REM ============================================================
REM This script stops all running backend services.
REM ============================================================

echo.
echo  ╔═══════════════════════════════════════════════════════════╗
echo  ║         Smart Document Scanner - Stop Services            ║
echo  ╚═══════════════════════════════════════════════════════════╝
echo.
echo Stopping all Java processes...
echo.

REM Kill all Java processes (be careful - this kills ALL Java processes)
taskkill /F /IM java.exe /T 2>nul

if %ERRORLEVEL% == 0 (
    echo ✓ All Java services have been stopped.
) else (
    echo No Java services were running.
)

echo.
echo Done!
pause
