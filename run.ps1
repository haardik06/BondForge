
$ErrorActionPreference = "Stop"

Write-Host "`n=== BondForge: Build and Run ===" -ForegroundColor Cyan

$existing = docker ps -aq --filter "name=^bondforge$"

if ($existing) {
    Write-Host "Removing previous BondForge container..."
    docker rm -f bondforge | Out-Null
}

Write-Host "`nBuilding Docker image..." -ForegroundColor Cyan
docker build -t bondforge .

if ($LASTEXITCODE -ne 0) {
    throw "Docker image build failed."
}

Write-Host "`nStarting BondForge..." -ForegroundColor Cyan
docker run -d --name bondforge -p 8080:8080 bondforge

if ($LASTEXITCODE -ne 0) {
    throw "Docker container failed to start."
}

$body = @{
    faceValue = 10000
    annualCouponRate = 0.08
    paymentsPerYear = 2
    issueDate = "2026-01-01"
    maturityDate = "2031-01-01"
    annualMarketYield = 0.07
    dayCountConvention = "ACT_365_FIXED"
} | ConvertTo-Json

Write-Host "`nWaiting for pricing API..." -ForegroundColor Cyan

$response = $null

for ($i = 1; $i -le 30; $i++) {
    try {
        $response = Invoke-RestMethod `
            -Uri "http://localhost:8080/api/bonds/price" `
            -Method Post `
            -ContentType "application/json" `
            -Body $body

        break
    }
    catch {
        Start-Sleep -Seconds 2
    }
}

if ($null -eq $response) {
    docker logs bondforge
    throw "BondForge API did not become ready."
}

Write-Host "`n=== BondForge is running successfully ===" -ForegroundColor Green
Write-Host "Sample calculated price: $($response.calculatedPrice)"
Write-Host "Cash flows returned: $($response.cashFlows.Count)"
Write-Host "API: http://localhost:8080"
