@echo off
REM ============================================================
REM TuckPro Business Manager - Build Release APK
REM ============================================================

setlocal enabledelayedexpansion

REM Set paths
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk
set PATH=%JAVA_HOME%\bin;%PATH%
set PROJECT_DIR=%~dp0

echo.
echo ============================================================
echo TuckPro Business Manager - Release APK Builder
echo ============================================================
echo.
echo Java: %JAVA_HOME%
echo Android SDK: %ANDROID_HOME%
echo Project: %PROJECT_DIR%
echo.

REM Check if Java exists
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: Java not found at %JAVA_HOME%
    pause
    exit /b 1
)

REM Check if project exists
if not exist "%PROJECT_DIR%build.gradle.kts" (
    echo ERROR: build.gradle.kts not found
    pause
    exit /b 1
)

REM Check if gradlew exists
if exist "%PROJECT_DIR%gradlew.bat" (
    echo Gradle wrapper found, skipping download
    goto :build
)

echo Downloading Gradle wrapper...
echo.

REM Try to download gradle wrapper
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "try { $ProgressPreference='SilentlyContinue'; ^
  $url='https://services.gradle.org/distributions/gradle-8.0-bin.zip'; ^
  $out='%PROJECT_DIR%gradle-8.0-bin.zip'; ^
  [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor [System.Net.SecurityProtocolType]::Tls12; ^
  Write-Host 'Downloading...'; ^
  Invoke-WebRequest -Uri $url -OutFile $out -TimeoutSec 300; ^
  Write-Host 'Download complete'; ^
  Write-Host 'Extracting...'; ^
  Expand-Archive -Path $out -DestinationPath '%PROJECT_DIR%' -Force; ^
  if(Test-Path '%PROJECT_DIR%gradle-8.0\bin\gradle.bat') { ^
    Copy-Item -Path '%PROJECT_DIR%gradle-8.0\bin\gradle.bat' -Destination '%PROJECT_DIR%gradlew.bat' -Force; ^
    Remove-Item -Path $out -Force; ^
    Remove-Item -Path '%PROJECT_DIR%gradle-8.0' -Recurse -Force; ^
    Write-Host 'Setup complete'; ^
  } else { ^
    Write-Host 'Error: gradle.bat not found'; ^
    exit 1; ^
  } } catch { Write-Host 'Download failed: ' $_; exit 1; }"

if errorlevel 1 (
    echo.
    echo WARNING: Could not download gradle wrapper
    echo.
    echo Using alternative method with embedded gradle...
    echo.
    goto :alt_build
)

:build
echo.
echo ============================================================
echo Building Release APK...
echo ============================================================
echo.

cd /d "%PROJECT_DIR%"
call gradlew.bat clean assemble release

if errorlevel 1 (
    echo.
    echo ERROR: Build failed!
    pause
    exit /b 1
)

goto :success

:alt_build
echo Using embedded gradle from Android Studio...
for /f "delims=" %%i in ('where /r "%ANDROID_HOME%\cmdline-tools" gradle.exe 2^>nul') do set GRADLE_EXE=%%i

if not defined GRADLE_EXE (
    echo ERROR: gradle not found
    echo Please use Android Studio GUI to build:
    echo 1. Open: C:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER
    echo 2. Build ^> Generate Signed Bundle / APK
    echo 3. Select APK and release variant
    pause
    exit /b 1
)

cd /d "%PROJECT_DIR%"
call "%GRADLE_EXE%" clean assemble release

if errorlevel 1 (
    echo.
    echo ERROR: Build failed!
    pause
    exit /b 1
)

:success
echo.
echo ============================================================
echo BUILD SUCCESSFUL!
echo ============================================================
echo.
echo APK location:
echo %PROJECT_DIR%app\build\outputs\apk\release\app-release.apk
echo.
echo File size:
for %%F in ("%PROJECT_DIR%app\build\outputs\apk\release\app-release.apk") do echo %%~zF bytes
echo.
echo Next steps:
echo 1. Create keystore (one-time):
echo    jarsigner -genkey -alias tuckpro_key -keyalg RSA -keysize 2048 -validity 9125 -keystore tuckpro.jks
echo.
echo 2. Sign the APK:
echo    jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore tuckpro.jks app-release-unsigned.apk tuckpro_key
echo.
echo 3. Upload to GitHub Releases
echo.
pause
