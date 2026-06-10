@echo off
REM ===== Java & Maven 环境配置 =====
REM 从项目根目录运行: cmd /c env.cmd
set JAVA_HOME=C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot
set MAVEN_HOME=%~dp0tools\maven
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

echo [OK] JAVA_HOME=%JAVA_HOME%
echo [OK] MAVEN_HOME=%MAVEN_HOME%
java -version
echo.
mvn --version