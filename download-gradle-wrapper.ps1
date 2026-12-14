# Download Gradle Wrapper JAR
$url = "https://services.gradle.org/distributions/gradle-8.0-bin.zip"
$outputPath = "$PSScriptRoot\gradle-8.0-bin.zip"
$extractPath = "$PSScriptRoot"

Write-Host "Downloading Gradle 8.0..."
Invoke-WebRequest -Uri $url -OutFile $outputPath

Write-Host "Extracting Gradle wrapper..."
Expand-Archive -Path $outputPath -DestinationPath $extractPath -Force

# Move wrapper files to correct location
$wrapperPath = "$extractPath\gradle-8.0\lib\gradle-wrapper.jar"
if (Test-Path $wrapperPath) {
    Copy-Item -Path $wrapperPath -Destination "$extractPath\gradle\wrapper\gradle-wrapper.jar" -Force
    Write-Host "Gradle wrapper JAR copied successfully"
} else {
    Write-Host "ERROR: gradle-wrapper.jar not found at $wrapperPath"
}

# Clean up
Remove-Item -Path $outputPath -Force
Remove-Item -Path "$extractPath\gradle-8.0" -Recurse -Force

Write-Host "Done! You can now run: gradlew.bat clean assemble release"
