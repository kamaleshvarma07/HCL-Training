# Local demonstration only. Provide an existing ACTIVE user and household.
# The key lives in this PowerShell session and is inherited by the local Java process.
param(
    [Parameter(Mandatory)][ValidateRange(1,2147483647)][int]$UserId,
    [Parameter(Mandatory)][ValidateRange(1,2147483647)][int]$HouseholdId,
    [switch]$Write
)
$ErrorActionPreference = 'Stop'
function ConvertTo-TokenSegment([byte[]]$Bytes) {
    [Convert]::ToBase64String($Bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
}
if ($Write -and $env:SPRING_PROFILES_ACTIVE -cne 'dev') {
    throw 'Write tokens require SPRING_PROFILES_ACTIVE=dev in this session.'
}
# Never sign a write token with an existing deployment key.
if ($Write -or !$env:PEBT_JWT_SECRET) {
    $key = New-Object byte[] 32
    $generator = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $generator.GetBytes($key) } finally { $generator.Dispose() }
    $env:PEBT_JWT_SECRET = [Convert]::ToBase64String($key)
}
$header = ConvertTo-TokenSegment ([Text.Encoding]::UTF8.GetBytes('{"alg":"HS256","typ":"JWT"}'))
$claims = @{
    iss = 'pebt'
    sub = [string]$UserId
    householdId = $HouseholdId
    scope = if ($Write) { 'read write' } else { 'read' }
    localReview = $true
    exp = [DateTimeOffset]::UtcNow.AddMinutes(15).ToUnixTimeSeconds()
} | ConvertTo-Json -Compress
$payload = ConvertTo-TokenSegment ([Text.Encoding]::UTF8.GetBytes($claims))
$unsigned = "$header.$payload"
$hmac = [Security.Cryptography.HMACSHA256]::new([Convert]::FromBase64String($env:PEBT_JWT_SECRET))
try {
    $signature = ConvertTo-TokenSegment ($hmac.ComputeHash([Text.Encoding]::ASCII.GetBytes($unsigned)))
    "$unsigned.$signature"
} finally {
    $hmac.Dispose()
}
