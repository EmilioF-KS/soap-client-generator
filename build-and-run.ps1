# Build and Run SOAP Client Generator
Write-Host "=== Building SOAP Client Generator ===" -ForegroundColor Cyan

# Set Maven path
$mavenHome = "C:\apache-maven-3.9.11-bin\apache-maven-3.9.11"
$mavenBin = Join-Path $mavenHome "bin\mvn.cmd"
$env:MAVEN_HOME = $mavenHome
$env:PATH = "$mavenHome\bin;$env:PATH"

Write-Host "Using Maven: $mavenBin" -ForegroundColor Yellow

# Check if Maven is available
if (!(Test-Path $mavenBin)) {
    Write-Host "Maven not found at: $mavenBin" -ForegroundColor Red
    exit 1
}

try {
    $mavenVersion = & $mavenBin -version 2>&1
    Write-Host "Maven found: $($mavenVersion | Select-Object -First 1)" -ForegroundColor Green
} catch {
    Write-Host "Maven not accessible. Please check the installation." -ForegroundColor Red
    exit 1
}

# Clean and compile
Write-Host "Cleaning and compiling..." -ForegroundColor Yellow
& $mavenBin clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Compilation successful!" -ForegroundColor Green

# Run the generator
Write-Host "`n=== Running SOAP Client Generator ===" -ForegroundColor Cyan
& $mavenBin exec:java "-Dexec.mainClass=com.chubb.generator.SoapClientGenerator"

if ($LASTEXITCODE -ne 0) {
    Write-Host "SOAP Client Generator failed!" -ForegroundColor Red
    exit 1
}

Write-Host "SOAP Client Generator completed successfully!" -ForegroundColor Green 