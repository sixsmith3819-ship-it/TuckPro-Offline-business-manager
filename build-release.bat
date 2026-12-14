@echo off
REM Set environment variables
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk
set PATH=%JAVA_HOME%\bin;%PATH%

REM Change to project directory
cd /d "%~dp0"

REM Find gradle from Android Studio
for /f "tokens=*" %%i in ('where /r "C:\Program Files\Android\Android Studio" gradle.exe 2^>nul') do set GRADLE_EXE=%%i

if not defined GRADLE_EXE (
    echo ERROR: gradle.exe not found in Android Studio
    exit /b 1
)

echo Using Gradle: %GRADLE_EXE%
echo JAVA_HOME: %JAVA_HOME%
echo ANDROID_HOME: %ANDROID_HOME%

REM Build release APK
%GRADLE_EXE% clean assemble release

echo.
echo Build complete!
echo APK location: app\build\outputs\apk\release\app-release.apk
pause
