@echo off
echo === Building SOAP Client Generator ===

REM Set Maven path
set MAVEN_HOME=C:\apache-maven-3.9.11-bin\apache-maven-3.9.11
set PATH=%MAVEN_HOME%\bin;%PATH%
set MAVEN_BIN=%MAVEN_HOME%\bin\mvn.cmd

echo Using Maven: %MAVEN_BIN%

REM Check if Maven is available
if not exist "%MAVEN_BIN%" (
    echo Maven not found at: %MAVEN_BIN%
    exit /b 1
)

echo Maven found. Cleaning and compiling...
"%MAVEN_BIN%" clean compile

if %errorlevel% neq 0 (
    echo Compilation failed!
    exit /b 1
)

echo Compilation successful!

echo.
echo === Running SOAP Client Generator ===
"%MAVEN_BIN%" exec:java -Dexec.mainClass="com.chubb.generator.SoapClientGenerator"

if %errorlevel% neq 0 (
    echo SOAP Client Generator failed!
    exit /b 1
)

echo SOAP Client Generator completed successfully!
pause 