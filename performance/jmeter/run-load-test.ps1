param(
    [ValidateSet("smoke", "load", "stress")]
    [string]$Profile = "smoke",
    [int]$Users = 0,
    [int]$RampUp = 0,
    [int]$Duration = 0,
    [int]$ThinkTimeMs = 150,
    [string]$TargetHost = "host.docker.internal",
    [int]$TargetPort = 8090,
    [string]$Protocol = "http",
    [string]$JMeterImage = "alpine/jmeter:5.6.3"
)

$ErrorActionPreference = "Stop"

switch ($Profile) {
    "smoke" {
        if ($Users -le 0) { $Users = 5 }
        if ($RampUp -le 0) { $RampUp = 5 }
        if ($Duration -le 0) { $Duration = 20 }
    }
    "load" {
        if ($Users -le 0) { $Users = 50 }
        if ($RampUp -le 0) { $RampUp = 15 }
        if ($Duration -le 0) { $Duration = 60 }
    }
    "stress" {
        if ($Users -le 0) { $Users = 150 }
        if ($RampUp -le 0) { $RampUp = 30 }
        if ($Duration -le 0) { $Duration = 90 }
    }
}

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$runName = "$Profile-$timestamp"
$resultsRoot = Join-Path $scriptDir "results"
$runDir = Join-Path $resultsRoot $runName
$reportDir = Join-Path $runDir "report"
New-Item -ItemType Directory -Force -Path $runDir | Out-Null

Write-Host "=== Apache JMeter Load Test ===" -ForegroundColor Cyan
Write-Host "Perfil:   $Profile (users=$Users, rampup=${RampUp}s, duration=${Duration}s, think=${ThinkTimeMs}ms)"
Write-Host "Alvo:     ${Protocol}://${TargetHost}:${TargetPort}"
Write-Host "Saida:    $runDir"

$volumeMount = "${scriptDir}:/tests"
$jtlRel = "/tests/results/$runName/results.jtl"
$logRel = "/tests/results/$runName/jmeter.log"
$reportRel = "/tests/results/$runName/report"

$dockerArgs = @(
    "run", "--rm",
    "--memory=1g",
    "--add-host=host.docker.internal:host-gateway",
    "-v", $volumeMount,
    $JMeterImage,
    "-n",
    "-t", "/tests/plataforma-academica-load.jmx",
    "-l", $jtlRel,
    "-j", $logRel,
    "-e", "-o", $reportRel,
    "-Jprotocol=$Protocol",
    "-Jhost=$TargetHost",
    "-Jport=$TargetPort",
    "-Jusers=$Users",
    "-Jrampup=$RampUp",
    "-Jduration=$Duration",
    "-Jthink_time_ms=$ThinkTimeMs"
)

& docker @dockerArgs
if ($LASTEXITCODE -ne 0) {
    throw "JMeter retornou codigo de erro $LASTEXITCODE. Verifique $runDir\jmeter.log"
}

$statsFile = Join-Path $reportDir "statistics.json"
if (Test-Path $statsFile) {
    Write-Host "`n=== Resumo por Endpoint (ms) ===" -ForegroundColor Green
    $stats = Get-Content -Raw -Encoding UTF8 $statsFile | ConvertFrom-Json
    $rows = @()
    foreach ($prop in $stats.PSObject.Properties) {
        $v = $prop.Value
        $rows += [PSCustomObject]@{
            Endpoint    = $v.transaction
            Samples     = $v.sampleCount
            Errors      = $v.errorCount
            "Err%"      = [math]::Round([double]$v.errorPct, 2)
            "Avg(ms)"   = [math]::Round([double]$v.meanResTime, 1)
            "p90(ms)"   = [math]::Round([double]$v.pct1ResTime, 1)
            "p95(ms)"   = [math]::Round([double]$v.pct2ResTime, 1)
            "p99(ms)"   = [math]::Round([double]$v.pct3ResTime, 1)
            "Req/s"     = [math]::Round([double]$v.throughput, 1)
        }
    }
    $rows | Sort-Object Endpoint | Format-Table -AutoSize
}

Write-Host "Dashboard HTML gerado em: $reportDir\index.html" -ForegroundColor Cyan
