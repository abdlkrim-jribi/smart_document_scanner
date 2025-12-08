@echo off
REM ============================================================
REM Smart Document Scanner - Full System Launcher
REM ============================================================
REM This script starts the entire system:
REM   1. All backend microservices
REM   2. Flutter client (optional)
REM ============================================================

echo.
echo  ╔═══════════════════════════════════════════════════════════╗
echo  ║      Smart Document Scanner - Full System Launcher        ║
echo  ╚═══════════════════════════════════════════════════════════╝
echo.

set BASE_DIR=%~dp0

REM Start backend services
echo Starting backend services...
call "%BASE_DIR%backend-java\start-all-services.bat"

echo.
echo  ════════════════════════════════════════════════════════════
echo.

:FLUTTER_PROMPT
echo Do you want to start the Flutter client? (Y/N)
set /p FLUTTER_CHOICE="> "

if /i "%FLUTTER_CHOICE%"=="Y" goto START_FLUTTER
if /i "%FLUTTER_CHOICE%"=="N" goto END
goto FLUTTER_PROMPT

:START_FLUTTER
echo.
echo Starting Flutter client...
start "Flutter Client" cmd /k "cd /d %BASE_DIR%client && flutter run"
goto END

:END
echo.
echo  ╔═══════════════════════════════════════════════════════════╗
echo  ║                     System Started!                       ║
echo  ╠═══════════════════════════════════════════════════════════╣
echo  ║  Backend: 6 services running                              ║
echo  ║  API:     http://localhost:8081/api/health                ║
echo  ║                                                           ║
echo  ║  To stop all services, run: stop-all-services.bat         ║
echo  ╚═══════════════════════════════════════════════════════════╝
echo.
pause
