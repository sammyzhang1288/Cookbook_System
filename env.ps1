# ===== Java & Maven 环境初始化 =====
# 从项目根目录运行: . .\env.ps1
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot"
$env:MAVEN_HOME = Join-Path $ScriptDir "tools\maven"
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"

Write-Host "[OK] JAVA_HOME = $env:JAVA_HOME" -ForegroundColor Green
Write-Host "[OK] MAVEN_HOME = $env:MAVEN_HOME" -ForegroundColor Green
java -version
Write-Output "---"
mvn.cmd --version