Write-Host "=== TEST DE VALIDATION AVEC TOKEN ===" -ForegroundColor Green
Write-Host ""

# Token de validation extrait des logs
$token = "0cb21e1b-0230-4ae4-8256-595b0e06da9b"
$url = "http://localhost:8080/api/auth/validate?token=$token"

Write-Host "Token à valider: $token" -ForegroundColor Yellow
Write-Host "URL: $url" -ForegroundColor Cyan
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri $url -Method GET
    Write-Host "✅ VALIDATION RÉUSSIE !" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host ""
    Write-Host "Contenu de la réponse (page HTML):" -ForegroundColor Yellow
    Write-Host $response.Content -ForegroundColor White
} catch {
    Write-Host "❌ Erreur lors de la validation:" -ForegroundColor Red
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

