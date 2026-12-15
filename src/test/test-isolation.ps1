$ErrorActionPreference = 'Stop'
$testRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$testData = Join-Path $testRoot 'target/history-test-pg'
$testBin = 'C:/Program Files/PostgreSQL/18/bin'
$testPort = '55439'
$testDatabase = 'isolation_test_' + (Get-Date -Format 'yyyyMMddHHmmss')
$names = @('DB_URL', 'DB_USERNAME', 'DB_PASSWORD', 'JWT_SECRET', 'MULTINOVA_ISOLATION_TEST', 'EMAIL_PROVIDER')
$previous = @{}
foreach ($name in $names) { $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
$process = Start-Process -FilePath "$testBin/postgres.exe" -ArgumentList @('-D', $testData, '-h', '127.0.0.1', '-p', $testPort) -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $testRoot 'target/isolation-pg.out') -RedirectStandardError (Join-Path $testRoot 'target/isolation-pg.err')
try {
    for ($attempt = 0; $attempt -lt 40; $attempt++) {
        & "$testBin/pg_isready.exe" -h 127.0.0.1 -p $testPort -U postgres -q
        if ($LASTEXITCODE -eq 0) { break }
        if ($process.HasExited) { throw 'Temporary PostgreSQL exited before startup' }
        Start-Sleep -Milliseconds 250
    }
    if ($process.HasExited) { throw 'Temporary PostgreSQL did not start' }
    $actualData = & "$testBin/psql.exe" -X -h 127.0.0.1 -p $testPort -U postgres -d postgres -Atc 'SHOW data_directory'
    if ($LASTEXITCODE -ne 0 -or [System.IO.Path]::GetFullPath($actualData.Trim()) -ne [System.IO.Path]::GetFullPath($testData)) { throw 'Refusing to access a different PostgreSQL instance' }
    & "$testBin/psql.exe" -X -h 127.0.0.1 -p $testPort -U postgres -d postgres -v ON_ERROR_STOP=1 -c "CREATE DATABASE $testDatabase"
    if ($LASTEXITCODE -ne 0) { throw 'Could not create isolated database' }
    $env:DB_URL = "jdbc:postgresql://127.0.0.1:$testPort/$testDatabase"
    $env:DB_USERNAME = 'postgres'
    $env:DB_PASSWORD = 'unused-in-isolated-test'
    $env:JWT_SECRET = 'isolated-test-secret-01234567890123456789'
    $env:MULTINOVA_ISOLATION_TEST = 'true'
    $env:EMAIL_PROVIDER = 'smtp'
    & mvn -f (Join-Path $testRoot 'pom.xml') '-Dtest=AccountIsolationIntegrationTests' test
    if ($LASTEXITCODE -ne 0) { throw 'Account isolation test failed' }
} finally {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
    if (!$process.HasExited) { & "$testBin/pg_ctl.exe" -D $testData stop -m fast -w }
}
