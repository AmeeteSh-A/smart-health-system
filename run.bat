@echo off
echo Compiling Project...
javac -cp ".;lib/*" *.java

echo.
echo Starting Server...
start "SHS Server" java -cp ".;lib/*" Server

echo.
echo Waiting for Server to initialize...
timeout /t 2 >nul

echo.
echo Starting Client...
start "SHS Client" java -cp ".;lib/*" LoginView

echo.
echo App Running! You can minimize this window.
pause