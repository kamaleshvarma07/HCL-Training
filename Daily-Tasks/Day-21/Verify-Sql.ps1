param(
    [string]$Mysql = 'mysql',
    [int]$Port = 3306,
    [string]$User = 'root',
    [string]$LoginPath
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$project = 'Project/Personal-Expense-Budget-Tracker/sql'
$mysqlArgs = @('--no-defaults')
if ($LoginPath) { $mysqlArgs += "--login-path=$LoginPath" }
$mysqlArgs += @('--protocol=tcp', '--host=127.0.0.1', "--port=$Port", '--batch', '--raw')
if (!$LoginPath) { $mysqlArgs += "--user=$User" }

# Every run creates new schemas. Existing schemas are never selected by this script.
$id = [guid]::NewGuid().ToString('N').Substring(0, 10)
$employees = "hcl_employees_$id"
$shop = "hcl_shop_$id"
$pebt = "hcl_pebt_$id"

function Invoke-Sql([string]$Sql, [string]$Database, [switch]$Headers, [int]$ExpectedError = 0) {
    $runArgs = $mysqlArgs
    if (!$Headers) { $runArgs += '--skip-column-names' }
    if ($Database) { $runArgs += $Database }
    $ErrorActionPreference = 'Continue'
    $lines = @($Sql | & $Mysql @runArgs 2>&1 | ForEach-Object { "$_" })
    $exitCode = $LASTEXITCODE
    if ($ExpectedError) {
        if ($exitCode -ne 1 -or ($lines -join ' ') -notmatch "ERROR $ExpectedError \(") {
            throw "Expected MySQL error $ExpectedError for $Sql. Received $exitCode / $lines"
        }
    }
    elseif ($exitCode -ne 0) { throw "MySQL error in $Database ($exitCode): $lines" }
    $lines
}

function Read-Sql([string]$File) {
    [IO.File]::ReadAllText((Join-Path $root $File))
}

function Run-File([string]$File, [string]$Database, [switch]$Headers) {
    Write-Host ">>> $File"
    Invoke-Sql (Read-Sql $File) $Database -Headers:$Headers
}

function Assert-Rows([string]$Label, [string[]]$Actual, [string]$Expected) {
    $compact = ($Actual -join ';').Replace([char]9, [char]'|')
    if ($compact -cne $Expected) {
        throw "$Label failed. Expected [$Expected]. Actual [$compact]."
    }
    Write-Host "PASS $Label ($($Actual.Count) rows)"
}

function Test-Rejections([string]$File, [string]$Database) {
    $cases = [regex]::Matches((Read-Sql $File), '(?m)^-- EXPECT (\d+) (\w+)\r?\n([^;\r\n]+;)')
    if (!$cases.Count) { throw "Missing test cases in $File" }
    foreach ($case in $cases) {
        $code = [int]$case.Groups[1].Value
        $label = $case.Groups[2].Value
        # Disconnect rolls back even if an invalid insert unexpectedly succeeds.
        $message = Invoke-Sql ("START TRANSACTION; " + $case.Groups[3].Value) $Database -ExpectedError $code
        $name = $label.Replace('ck_txn_occurrence_missing_date', 'ck_txn_occurrence')
        if ($name -match '^(ck|fk|uq)_' -and ($message -join ' ') -notmatch "\b$name\b") {
            throw "Wrong constraint for $label ($message)"
        }
        Write-Host "PASS $label (MySQL $code)"
    }
    Write-Host "PASS $Database rejected all $($cases.Count) invalid inserts"
}

Invoke-Sql 'SELECT VERSION() AS mysql_version, @@port AS port;' '' -Headers
Invoke-Sql "CREATE DATABASE $employees; CREATE DATABASE $shop; CREATE DATABASE $pebt;" ''
Write-Host "Fresh schemas: $employees, $shop, $pebt"

$employeeRows = @(Run-File 'Daily-Tasks/Day-19/employees.sql' $employees)
$employeeRows
$answers = @('10,11,12,13,14,15,16', '1,2,3,4,5,6', '1,2,6,7,11,12,16,17,21,22,26,27',
    '4,8,12,16,20,24,28', '3,13,18,23', '30,29,28', '2,14,26,6,18,30,10,22', '7,14,21,28',
    '1,2,3', '1,2,3,4', '30,29,27,26,25,24,23,22', '8')
$offset = 0
for ($i = 0; $i -lt $answers.Count; $i++) {
    $last = $offset + $answers[$i].Split(',').Count - 1
    $actual = $employeeRows[$offset..$last] | ForEach-Object { ($_ -split '\t')[0] }
    Assert-Rows ("Employee Q{0:D2}" -f ($i + 1)) $actual $answers[$i].Replace(',', ';')
    $offset = $last + 1
}
Assert-Rows 'Employee update/delete rollback' $employeeRows[$offset..($employeeRows.Count - 1)] '1|38000.00;1|37500.00;30|110000.00'
Assert-Rows 'Employee count' (Invoke-Sql 'SELECT COUNT(*) FROM employees;' $employees) '30'

Run-File "$project/schema.sql" $pebt
Run-File "$project/seed.sql" $pebt
$tables = 'app_user','household','household_member','account','category','tag','recurring_rule','txn','txn_tag','budget','alert'
$countSql = ($tables | ForEach-Object { 'SELECT COUNT(*) FROM ' + $_ }) -join '; '
$expectedCounts = '20;20;22;21;20;21;20;25;23;22;21'
Assert-Rows 'PEBT seed counts (11 tables)' (Invoke-Sql $countSql $pebt) $expectedCounts
Assert-Rows 'Day 18 foreign keys' (Invoke-Sql 'SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE();' $pebt) '14'
$crud = @(Run-File "$project/queries.sql" $pebt)
$crud
Assert-Rows 'PEBT CRUD and rollback' $crud '990019|18.00;990019|19.00;0;0;99.00;20.00;24|25.00|2026-02-10|Groceries;23|20.00|2026-02-17|Bus pass top-up'

Run-File 'Daily-Tasks/Day-20/ecommerce.sql' $shop
$shopReports = @(Run-File 'Daily-Tasks/Day-20/joins.sql' $shop)
$shopReports
Assert-Rows 'All 10 e-commerce reports' $shopReports (
    '4|Dia;1|Kitchen|130.00;2|Office|180.00;3|Garden|0.00;Office|45.00;' +
    'Felix|Eva;Gia|Eva;Hamid|Felix;NULL|NULL|3|Spare Supply;1|Pan|1|North Supply;2|Mug|1|North Supply;' +
    '3|Lamp|2|Bright Trade;4|Notebook|NULL|NULL;5|Gloves|NULL|NULL;Anika|2|2;Ben|1|1;Chen|1|1;Dia|0|1;' +
    '1|120.00;2|40.00;3|130.00;Mug|4;Notebook|6;North Supply|2;Bright Trade|1;Spare Supply|0;77.50')
$pebtReports = @(Run-File "$project/reports.sql" $pebt)
$pebtReports
Assert-Rows 'All five PEBT reports' $pebtReports (
    'groceries|25.00;transport|120.00;2026-01|0.00|45.00;2026-02|2750.00|145.00;' +
    'groceries|50.00|25.00|50.00;transport|100.00|120.00|120.00;utilities|200.00|0.00|0.00;' +
    '1|Everyday bank|190.00|4660.00;21|Emergency savings|0.00|500.00;transport|100.00|120.00|20.00')

Run-File 'Daily-Tasks/Day-21/constraints.sql' $shop -Headers
Run-File "$project/constraints.sql" $pebt -Headers
$actions = @(Run-File 'Daily-Tasks/Day-21/cascade.sql' $shop)
$actions
Assert-Rows 'Default date, cascade, SET NULL, and rollback' $actions '1;1|1;0|0;990021|NULL;0'
Invoke-Sql 'START TRANSACTION; DELETE FROM customer WHERE customer_id = 1;' $shop -ExpectedError 1451
Write-Host 'PASS RESTRICT on customer delete'
Test-Rejections 'Daily-Tasks/Day-21/constraint-tests.sql' $shop
Test-Rejections "$project/constraint-tests.sql" $pebt

$indexSql = "SELECT INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND INDEX_NAME IN ('ix_txn_account_date','ix_budget_household_month') GROUP BY INDEX_NAME ORDER BY INDEX_NAME;"
Assert-Rows 'PEBT index definitions' (Invoke-Sql $indexSql $pebt) 'ix_budget_household_month|household_id,budget_month,category_id;ix_txn_account_date|account_id,txn_date'
Assert-Rows 'Shop reporting view' (Invoke-Sql 'SELECT order_id, order_total FROM v_shop_order_totals ORDER BY order_id;' $shop) '1|120.00;2|40.00;3|130.00;4|20.00'
Assert-Rows 'PEBT threshold view (0, 80, 100)' (Invoke-Sql 'SELECT household_id, category_key, spent, current_threshold FROM v_budget_status WHERE household_id IN (1,2) ORDER BY household_id, category_key;' $pebt) '1|groceries|25.00|0;1|transport|120.00|100;1|utilities|0.00|0;2|utilities|115.00|80'
Assert-Rows 'PEBT counts after invalid inserts' (Invoke-Sql $countSql $pebt) $expectedCounts
Write-Host 'PASS all Day 19-21 checks'
