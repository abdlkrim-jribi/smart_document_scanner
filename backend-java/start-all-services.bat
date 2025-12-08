@echo off
REM ============================================================
REM Smart Document Scanner - Backend Startup Script
REM ============================================================
REM This script starts all 6 backend microservices in the correct order.
REM Each service runs in its own terminal window.
REM 
REM Service startup order:
REM   1. Storage Service    (RMI port 1102)
REM   2. NLP Service        (RMI port 1101)
REM   3. Translator Service (RMI port 1100)
REM   4. OCR Service        (RMI port 1099)
REM   5. Image Processing   (TCP: 9999, UDP: 8888)
REM   6. API Gateway        (HTTP port 8080)
REM ============================================================

echo.
echo  ╔═══════════════════════════════════════════════════════════╗
echo  ║        Smart Document Scanner - Backend Launcher          ║
echo  ╠═══════════════════════════════════════════════════════════╣
echo  ║  Starting all microservices...                            ║
echo  ╚═══════════════════════════════════════════════════════════╝
echo.

set BASE_DIR=%~dp0

REM ============================================================
REM Step 1: Start Storage Service (RMI port 1102)
REM ============================================================
echo [1/6] Starting Storage Service (port 1102)...
start "Storage Service (1102)" cmd /k "cd /d %BASE_DIR%storage-service && echo Starting Storage Service... && mvn compile exec:java -Dexec.mainClass=com.scanner.storage.StorageServer"
timeout /t 5 /nobreak > nul

REM ============================================================
REM Step 2: Start NLP Service (RMI port 1101)
REM ============================================================
echo [2/6] Starting NLP Service (port 1101)...
start "NLP Service (1101)" cmd /k "cd /d %BASE_DIR%nlp-service && echo Starting NLP Service... && mvn compile exec:java -Dexec.mainClass=com.scanner.nlp.NLPServer"
timeout /t 5 /nobreak > nul

REM ============================================================
REM Step 3: Start Translator Service (RMI port 1100)
REM ============================================================
echo [3/6] Starting Translator Service (port 1100)...
start "Translator Service (1100)" cmd /k "cd /d %BASE_DIR%translator-service && echo Starting Translator Service... && mvn compile exec:java -Dexec.mainClass=com.scanner.translator.TranslatorServer"
timeout /t 5 /nobreak > nul

REM ============================================================
REM Step 4: Start OCR Service (RMI port 1099)
REM ============================================================
echo [4/6] Starting OCR Service (port 1099)...
start "OCR Service (1099)" cmd /k "cd /d %BASE_DIR%ocr-service && echo Starting OCR Service... && mvn compile exec:java -Dexec.mainClass=com.scanner.ocr.OCRServer"
timeout /t 5 /nobreak > nul

REM ============================================================
REM Step 5: Start Image Processing Service (TCP: 9999, UDP: 8888)
REM ============================================================
echo [5/6] Starting Image Processing Service (ports 8888, 9999)...
start "Image Processing (8888/9999)" cmd /k "cd /d %BASE_DIR%image-processing-service && echo Starting Image Processing Service... && mvn compile exec:java -Dexec.mainClass=com.scanner.image.ImageProcessingServer"
timeout /t 5 /nobreak > nul

REM ============================================================
REM Step 6: Start API Gateway (HTTP port 8080)
REM ============================================================
echo [6/6] Starting API Gateway (port 8080)...
start "API Gateway (8080)" cmd /k "cd /d %BASE_DIR%api-gateway && echo Starting API Gateway... && mvn spring-boot:run"

echo.
echo  ╔═══════════════════════════════════════════════════════════╗
echo  ║                    All Services Started!                  ║
echo  ╠═══════════════════════════════════════════════════════════╣
echo  ║  6 terminal windows have been opened.                     ║
echo  ║                                                           ║
echo  ║  Wait for all services to initialize (about 30-60 sec)   ║
echo  ║  Then test with: curl http://localhost:8081/api/health   ║
echo  ║                                                           ║
echo  ║  Services:                                                ║
echo  ║    - API Gateway:       http://localhost:8081             ║
echo  ║    - Image Processing:  TCP 9999, UDP 8888                ║
echo  ║    - OCR Service:       RMI 1099                          ║
echo  ║    - Translator:        RMI 1100                          ║
echo  ║    - NLP Service:       RMI 1101                          ║
echo  ║    - Storage Service:   RMI 1102                          ║
echo  ╚═══════════════════════════════════════════════════════════╝
echo.
pause
