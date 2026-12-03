$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path $root 'easy-campus-link-front\admin'
$stdout = Join-Path $root 'admin-dev.log'
$stderr = Join-Path $root 'admin-dev.err.log'

Start-Process -FilePath 'pnpm.cmd' `
  -ArgumentList 'dev' `
  -WorkingDirectory $dir `
  -RedirectStandardOutput $stdout `
  -RedirectStandardError $stderr `
  -WindowStyle Hidden
