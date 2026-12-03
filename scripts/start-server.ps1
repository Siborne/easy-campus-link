$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
$env:DB_URL = 'jdbc:mysql://localhost:3308/easy_campus_link?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '123456'
$env:SERVER_PORT = '18080'
Remove-Item Env:GATEWAY_PORT -ErrorAction SilentlyContinue
$env:REDIS_HOST = 'localhost'
$env:REDIS_PORT = '6379'
$env:MINIO_ENDPOINT = 'http://127.0.0.1:9000'
$env:MINIO_ACCESS_KEY = 'campus'
$env:MINIO_SECRET_KEY = 'campus-secret'
$env:MINIO_BUCKET = 'campus'
$env:MINIO_PUBLIC_BASE = 'http://127.0.0.1:9000'
$env:EMAIL_ENABLED = 'true'
$env:MAIL_HOST = 'localhost'
$env:MAIL_PORT = '1025'
$env:EMAIL_FROM = 'no-reply@easy-campus-link.local'
$env:CAPTCHA_DEV_CODE = '1234'
$env:JWT_SECRET = 'local-e2e-secret-local-e2e-secret-local-e2e'

$root = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $root 'easy-campus-link-backend\easy-campus-link-server\target\easy-campus-link-server-1.0.0-SNAPSHOT.jar'
$stdout = Join-Path $root 'server-e2e.log'
$stderr = Join-Path $root 'server-e2e.err.log'

Start-Process -FilePath (Join-Path $env:JAVA_HOME 'bin\java.exe') `
  -ArgumentList '-Dapp.mock-data.enabled=true', '-Dapp.scheduling.enabled=true', '-jar', $jar `
  -RedirectStandardOutput $stdout `
  -RedirectStandardError $stderr `
  -WindowStyle Hidden
