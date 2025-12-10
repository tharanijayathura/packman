@echo off
echo Compiling PacMan game...
javac *.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)
echo Compilation successful!
echo Starting PacMan game...
java App
pause

