$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
$env:GATEWAY_PORT = '8088'
Remove-Item Env:SERVER_PORT -ErrorAction SilentlyContinue
$env:CAMPUS_API_URI = 'http://localhost:18080'
$env:CAMPUS_API_HOST = 'localhost'
$env:CAMPUS_API_PORT = '18080'

$root = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $root 'easy-campus-link-backend\easy-campus-link-gateway\target\easy-campus-link-gateway-1.0.0-SNAPSHOT.jar'
$stdout = Join-Path $root 'gateway-e2e.log'
$stderr = Join-Path $root 'gateway-e2e.err.log'

Start-Process -FilePath (Join-Path $env:JAVA_HOME 'bin\java.exe') `
  -ArgumentList '-jar', $jar `
  -RedirectStandardOutput $stdout `
  -RedirectStandardError $stderr `
  -WindowStyle Hidden
