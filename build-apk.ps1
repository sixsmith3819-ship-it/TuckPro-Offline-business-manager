# Build Release APK Script
$JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$ANDROID_HOME = "$env:USERPROFILE\AppData\Local\Android\Sdk"
$PROJECT_DIR = "c:\Users\terre\Desktop\TUCK PRO BUSINESS MANAGER"
$GRADLE_URL = "https://services.gradle.org/distributions/gradle-8.0-bin.zip"
$GRADLE_ZIP = "$PROJECT_DIR\gradle-8.0-bin.zip"
$GRADLE_DIR = "$PROJECT_DIR\gradle-8.0"

Write-Host "======================================"
Write-Host "TuckPro APK Build Script"
Write-Host "======================================"
Write-Host ""

# Set environment
$env:JAVA_HOME = $JAVA_HOME
$env:ANDROID_HOME = $ANDROID_HOME
$env:PATH = "$JAVA_HOME\bin;$env:PATH"

Write-Host "✓ JAVA_HOME: $env:JAVA_HOME"
Write-Host "✓ ANDROID_HOME: $env:ANDROID_HOME"
Write-Host ""

# Check if gradlew already exists
if (Test-Path "$PROJECT_DIR\gradlew.bat") {
    Write-Host "✓ Gradle wrapper already exists"
    Write-Host ""
    Write-Host "Building APK..."
    cd $PROJECT_DIR
    & ".\gradlew.bat" clean assemble release
    exit
}

Write-Host "Downloading Gradle 8.0..."
Write-Host "URL: $GRADLE_URL"
Write-Host ""

try {
    # Download gradle
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest -Uri $GRADLE_URL -OutFile $GRADLE_ZIP -TimeoutSec 300
    Write-Host "✓ Download complete"
    Write-Host ""
    
    # Extract
    Write-Host "Extracting Gradle..."
    Expand-Archive -Path $GRADLE_ZIP -DestinationPath $PROJECT_DIR -Force
    Write-Host "✓ Extraction complete"
    Write-Host ""
    
    # Copy gradle wrapper to project
    Write-Host "Setting up gradle wrapper..."
    if (Test-Path "$GRADLE_DIR\bin\gradle.bat") {
        Copy-Item -Path "$GRADLE_DIR\bin\gradle.bat" -Destination "$PROJECT_DIR\gradlew.bat" -Force
        Write-Host "✓ Gradle wrapper ready"
    } else {
        Write-Host "✗ ERROR: gradle.bat not found"
        exit 1
    }
    
    # Cleanup
    Remove-Item -Path $GRADLE_ZIP -Force
    Remove-Item -Path $GRADLE_DIR -Recurse -Force
    
    Write-Host ""
    Write-Host "Building APK..."
    cd $PROJECT_DIR
    & ".\gradlew.bat" clean assemble release
    
} catch {
    Write-Host "✗ Error: $_"
    Write-Host ""
    Write-Host "Network error detected. Try alternative method:"
    Write-Host "1. Use Android Studio directly (GUI)"
    Write-Host "2. Check internet connection"
    exit 1
}
