param(
    [Parameter(Mandatory)] [string]$Mysql,
    [int]$Port = 3306,
    [string]$LoginPath,
    [string]$User = 'root'
)

$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$project = Join-Path $repo 'Project/Personal-Expense-Budget-Tracker'
$nonce = [guid]::NewGuid().ToString('N').Substring(0, 10)
$bank = "hcl_day23_shop_$nonce"
$pebt = "hcl_day23_pebt_$nonce"
$options = @('--protocol=TCP', '--host=127.0.0.1', "--port=$Port", '--batch', '--raw', '--skip-column-names')
if ($LoginPath) { $options = @("--login-path=$LoginPath") + $options }
else { $options += "--user=$User" }

function Invoke-MySql([string]$Sql, [string]$Schema) {
    $arguments = $options
    if ($Schema) { $arguments += $Schema }
    $result = $Sql | & $Mysql @arguments
    if ($LASTEXITCODE -ne 0) { throw "MySQL failed with exit code $LASTEXITCODE" }
    $result
}

function Assert-Rows([string]$Label, [string[]]$Actual, [string[]]$Expected) {
    if (($Actual -join ([Environment]::NewLine)) -cne ($Expected -join ([Environment]::NewLine))) {
        throw "$Label returned unexpected rows: $($Actual -join ', ')"
    }
    "PASS $Label ($($Actual.Count) rows)"
    $Actual
}

$version = Invoke-MySql 'SELECT VERSION();'
if ($version -notmatch '^8\.') { throw "MySQL 8 required. Connected to $version." }
"MySQL $version"
Invoke-MySql "CREATE DATABASE $bank; CREATE DATABASE $pebt;"
"Fresh schemas $bank and $pebt"

$shopRows = @(Invoke-MySql (Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'reports.sql')) $bank)
Assert-Rows 'D4 totals including zero and D5 HAVING threshold and D6 distinct paid orders' $shopRows @(
    "1,Ada,0.30", "2,Ben,10.00", "3,Cy,0.00", "4,Drew,10.01", "5,Eve,0.00",
    "4,10.01", "1,1", "2,1", "3,0", "4,1", "5,0" | ForEach-Object { $_.Replace(',', [char]9) }
)

foreach ($file in 'schema.sql', 'seed.sql', 'constraints.sql') {
    $null = Invoke-MySql (Get-Content -Raw -LiteralPath (Join-Path $project "sql/$file")) $pebt
}
$pebtRows = @(Invoke-MySql (Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'pebt-review.sql')) $pebt)
Assert-Rows 'P3 missing zero-spend budget and P4 multi-tag inflation, before and after correction' $pebtRows @(
    "groceries,25.00", "transport,120.00",
    "groceries,25.00", "transport,120.00", "utilities,0.00",
    "groceries,25.00", "transport,140.00",
    "groceries,25.00", "transport,120.00" | ForEach-Object { $_.Replace(',', [char]9) }
)

& java (Join-Path $PSScriptRoot 'StreamPipelineCheck.java')
if ($LASTEXITCODE -ne 0) { throw 'Daily Java checks failed' }

$classes = Join-Path $env:TEMP "hcl-day23-java-$nonce"
New-Item -ItemType Directory $classes | Out-Null
$sources = @(Get-ChildItem -LiteralPath (Join-Path $project 'src/main/java') -Recurse -Filter '*.java' |
    ForEach-Object FullName)
& javac -encoding UTF-8 -d $classes @sources (Join-Path $PSScriptRoot 'PebtStreamCheck.java')
if ($LASTEXITCODE -ne 0) { throw 'Project Java compilation failed' }
& java -cp $classes PebtStreamCheck
if ($LASTEXITCODE -ne 0) { throw 'Project Java checks failed' }
