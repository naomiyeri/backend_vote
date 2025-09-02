Write-Host "=== TEST DE CONNEXION APRÈS VALIDATION ===" -ForegroundColor Green
Write-Host ""

$headers = @{
    "Content-Type" = "application/json"
}

# Informations de connexion correctes
$body = @{
    email = "gongoyeri3@gmail.com"
    password = "1001GYn@"
} | ConvertTo-Json

Write-Host "Tentative de connexion avec :" -ForegroundColor Yellow
Write-Host "Email: $($body.email)" -ForegroundColor Cyan
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers $headers -Body $body
    Write-Host "✅ CONNEXION RÉUSSIE !" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Token JWT reçu :" -ForegroundColor Green
    Write-Host $response.Content -ForegroundColor White
    
    # Extraire le token pour utilisation
    $responseData = $response.Content | ConvertFrom-Json
    $token = $responseData.token
    Write-Host ""
    Write-Host "🎯 Votre token JWT :" -ForegroundColor Yellow
    Write-Host $token -ForegroundColor White
    Write-Host ""
    Write-Host "💡 Utilisez ce token dans votre frontend pour les requêtes authentifiées !" -ForegroundColor Cyan
    
} catch {
    Write-Host "❌ ERREUR DE CONNEXION" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}
