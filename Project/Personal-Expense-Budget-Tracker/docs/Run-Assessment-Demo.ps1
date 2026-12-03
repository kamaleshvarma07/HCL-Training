$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$month = Get-Date -Format 'yyyy-MM'
$csv = Join-Path $PSScriptRoot 'sample-transactions.csv'
$actions = @(
    'invalid',
    '1', 'Review cash', 'Cash', '100.00',
    '2', 'manage',
    '1', '2', 'INCOME', '25.00', 'Salary', 'Demo income',
    '1', '2', 'EXPENSE', '8.00', 'Food', 'Demo expense',
    '2', '1', 'INCOME', '30.00', 'Salary', 'Edited demo income',
    '1', '2', 'EXPENSE', '1.00', 'Misc', 'Temporary expense',
    '3', '3',
    '5', '3', '2',
    '5', 'Food', '10.00', $month,
    '6', $month,
    '2', 'manage', '1', '2', 'EXPENSE', '2.00', 'Food', 'At limit', '5',
    '6', $month,
    '4', '2', 'EXPENSE', '1.00', 'Transit', '1', (Get-Date -Format 'yyyy-MM-01'), 'Pass',
    '7', $csv,
    '8', '9'
)

$output = $actions | & java -cp (Join-Path $project 'target/classes') Main
$exitCode = $LASTEXITCODE
$output
if ($exitCode -ne 0) {
    throw "Java exited with code $exitCode"
}

$expected = @(
    'Invalid choice. Please enter a number.'
    'Created account 2 with opening balance 100.00.'
    'Added transaction 1. Running balance: 125.00'
    'Edited transaction 1. Running balance: 122.00'
    'Deleted transaction 3. Running balance: 122.00'
    'Account 2 current balance: 122.00'
    'alerts=[80]'
    'alerts=[80, 100]'
    'Applied 1 due occurrence(s)'
    'Imported 3 transaction(s).'
    'Monthly trend'
    'Category split'
    'Exiting application...'
)
$console = $output -join "`n"
foreach ($marker in $expected) {
    if (!$console.Contains($marker)) {
        throw "Missing demo output: $marker"
    }
}
'PASS: console recovery, account and transaction CRUD, balance, budget thresholds, recurrence, import, and insights'
