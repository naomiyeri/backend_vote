Write-Host "=== TEST COMPLET DU SYSTÈME DE VALIDATION D'EMAIL ===" -ForegroundColor Green
Write-Host ""

# Étape 1 : Inscription d'un nouvel utilisateur
Write-Host "1. Inscription d'un nouvel utilisateur..." -ForegroundColor Yellow

$headers = @{
    "Content-Type" = "application/json"
}

$body = @{
    nom = "Test"
    prenom = "Validation"
    email = "testvalidation@gmail.com"
    motDePasse = "Password123!"
    role = "ETUDIANT"
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -Headers $headers -Body $body
    Write-Host "✅ Inscription réussie !" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor Cyan
    Write-Host ""
    
    # Extraire le message pour voir si l'email a été envoyé
    $responseData = $response.Content | ConvertFrom-Json
    Write-Host "Message: $($responseData.message)" -ForegroundColor Yellow
    Write-Host ""
    
} catch {
    Write-Host "❌ Erreur lors de l'inscription:" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    }
    Write-Host ""
}

# Étape 2 : Test de connexion AVANT validation (doit échouer)
Write-Host "2. Test de connexion AVANT validation (doit échouer)..." -ForegroundColor Yellow

$loginBody = @{
    email = "testvalidation@gmail.com"
    password = "Password123!"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers $headers -Body $loginBody
    Write-Host "❌ ERREUR: La connexion a réussi alors qu'elle aurait dû échouer !" -ForegroundColor Red
    Write-Host "Status: $($loginResponse.StatusCode)" -ForegroundColor Red
} catch {
    Write-Host "✅ Connexion correctement refusée (email non validé)" -ForegroundColor Green
    if ($_.Exception.Response) {
        Write-Host "Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Green
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Message: $responseBody" -ForegroundColor Cyan
    }
}
Write-Host ""

# Étape 3 : Instructions pour l'utilisateur
Write-Host "3. Instructions pour tester la validation :" -ForegroundColor Yellow
Write-Host "   - Vérifiez votre email: testvalidation@gmail.com" -ForegroundColor White
Write-Host "   - Cliquez sur le lien de validation dans l'email" -ForegroundColor White
Write-Host "   - Ou utilisez le script test_validation_token.ps1 avec le token" -ForegroundColor White
Write-Host ""

Write-Host "=== FIN DU TEST ===" -ForegroundColor Green

