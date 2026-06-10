# ===== Java & Maven 环境初始化 =====
# 运行此脚本后再启动后端或 Maven 命令
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot"
$env:MAVEN_HOME = "C:\Users\ypzha\Documents\我的项目一号\tools\maven"
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"

Write-Host "[OK] JAVA_HOME = $env:JAVA_HOME" -ForegroundColor Green
Write-Host "[OK] MAVEN_HOME = $env:MAVEN_HOME" -ForegroundColor Green
java -version
Write-Output "---"
mvn.cmd --version
