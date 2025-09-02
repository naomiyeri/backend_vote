Write-Host "=== INSCRIPTION D'UN NOUVEAU COMPTE ===" -ForegroundColor Green
Write-Host ""

$headers = @{
    "Content-Type" = "application/json"
}

$body = @{
    nom = "Test"
    prenom = "Connexion"
    email = "testconnexion@gmail.com"
    motDePasse = "Password123!"
    role = "ETUDIANT"
} | ConvertTo-Json

Write-Host "Inscription avec :" -ForegroundColor Yellow
Write-Host "Email: testconnexion@gmail.com" -ForegroundColor Cyan
Write-Host "Mot de passe: Password123!" -ForegroundColor Cyan
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -Headers $headers -Body $body
    Write-Host "✅ INSCRIPTION RÉUSSIE !" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor White
    Write-Host ""
    Write-Host "📧 Vérifiez votre email testconnexion@gmail.com pour valider le compte" -ForegroundColor Yellow
    
} catch {
    Write-Host "❌ ERREUR D'INSCRIPTION" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
}

