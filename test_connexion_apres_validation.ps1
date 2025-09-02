Write-Host "=== TEST DE CONNEXION APRÈS VALIDATION ===" -ForegroundColor Green
Write-Host ""

$headers = @{
    "Content-Type" = "application/json"
}

$body = @{
    email = "openclassyeri@gmail.com"
    password = "Password123!"
} | ConvertTo-Json

Write-Host "Tentative de connexion avec :" -ForegroundColor Yellow
Write-Host "Email: openclassyeri@gmail.com" -ForegroundColor Cyan
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers $headers -Body $body
    Write-Host "✅ CONNEXION RÉUSSIE !" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host ""
    Write-Host "Token JWT reçu :" -ForegroundColor Yellow
    $responseData = $response.Content | ConvertFrom-Json
    Write-Host $responseData.token -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Rôle: $($responseData.role)" -ForegroundColor Green
} catch {
    Write-Host "❌ Erreur lors de la connexion:" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "=== FIN DU TEST ===" -ForegroundColor Green

