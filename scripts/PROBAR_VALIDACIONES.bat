@echo off
setlocal
cd /d "%~dp0.."
if not exist "target\validaciones" mkdir "target\validaciones"
javac -encoding UTF-8 -d "target\validaciones" "src\main\java\es\ticketdesk\validation\Validators.java" "src\test\java\es\ticketdesk\validation\ValidationChecks.java"
if errorlevel 1 goto error
java -cp "target\validaciones" es.ticketdesk.validation.ValidationChecks
if errorlevel 1 goto error
pause
exit /b 0
:error
echo ERROR: Comprueba que tienes Java JDK 21 instalado.
pause
exit /b 1
