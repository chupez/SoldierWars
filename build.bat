@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK 17 or newer is required. javac was not found on PATH.
  exit /b 1
)
where jar >nul 2>nul
if errorlevel 1 (
  echo ERROR: The JDK jar tool was not found on PATH.
  exit /b 1
)

if exist build rmdir /s /q build
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist

dir /s /b src\*.java > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 (
  echo Build failed. Review the compiler messages above.
  exit /b 1
)

xcopy /E /I /Y res build\classes >nul
jar --create --file dist\SoldierWars.jar --main-class main.MainClass -C build\classes .
if errorlevel 1 (
  echo JAR packaging failed.
  exit /b 1
)

echo.
echo Build successful: dist\SoldierWars.jar
endlocal
