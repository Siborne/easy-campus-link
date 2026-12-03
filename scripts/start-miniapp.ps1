$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path $root 'easy-campus-link-front\miniapp'
$stdout = Join-Path $root 'miniapp-dev.log'
$stderr = Join-Path $root 'miniapp-dev.err.log'

Start-Process -FilePath 'pnpm.cmd' `
  -ArgumentList 'dev:h5' `
  -WorkingDirectory $dir `
  -RedirectStandardOutput $stdout `
  -RedirectStandardError $stderr `
  -WindowStyle Hidden
