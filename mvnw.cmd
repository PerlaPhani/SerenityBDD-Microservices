@REM Maven Wrapper script for Windows
@REM Downloads and runs Maven if not installed locally

@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
set "WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"
set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper"

for /f "tokens=2 delims==" %%a in ('findstr "distributionUrl" "%WRAPPER_PROPERTIES%"') do set "DIST_URL=%%a"
if "%DIST_URL%"=="" set "DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"

set "MAVEN_VERSION=3.9.9"
set "MAVEN_INSTALL=%MAVEN_HOME%\dists\apache-maven-%MAVEN_VERSION%"

if not exist "%MAVEN_INSTALL%\bin\mvn.cmd" (
    echo Downloading Maven %MAVEN_VERSION%...
    mkdir "%MAVEN_HOME%\dists" 2>nul
    powershell -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%TEMP%\maven.zip'"
    powershell -Command "Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%MAVEN_HOME%\dists' -Force"
    del "%TEMP%\maven.zip"
    echo Maven %MAVEN_VERSION% installed.
)

"%MAVEN_INSTALL%\bin\mvn.cmd" %*
