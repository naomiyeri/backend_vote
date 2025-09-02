Write-Host "=== DÉPLOIEMENT SUR RENDER ===" -ForegroundColor Green
Write-Host ""

Write-Host "Render est une excellente alternative à Heroku !" -ForegroundColor Cyan
Write-Host ""

Write-Host "=== ÉTAPES DE DÉPLOIEMENT ===" -ForegroundColor Yellow

Write-Host "1. 📝 Créer un compte sur Render.com" -ForegroundColor White
Write-Host "   - Allez sur https://render.com" -ForegroundColor Gray
Write-Host "   - Créez un compte gratuit" -ForegroundColor Gray

Write-Host ""
Write-Host "2. 🔗 Connecter votre repository GitHub" -ForegroundColor White
Write-Host "   - Poussez votre code sur GitHub" -ForegroundColor Gray
Write-Host "   - Connectez votre repo à Render" -ForegroundColor Gray

Write-Host ""
Write-Host "3. 🚀 Créer un nouveau Web Service" -ForegroundColor White
Write-Host "   - Cliquez sur 'New +' puis 'Web Service'" -ForegroundColor Gray
Write-Host "   - Sélectionnez votre repository" -ForegroundColor Gray
Write-Host "   - Nom: vote-backend" -ForegroundColor Gray
Write-Host "   - Environment: Java" -ForegroundColor Gray
Write-Host "   - Build Command: mvn clean package -DskipTests" -ForegroundColor Gray
Write-Host "   - Start Command: java -jar target/backend_Vote-0.0.1-SNAPSHOT.jar" -ForegroundColor Gray

Write-Host ""
Write-Host "4. 🗄️ Créer une base de données PostgreSQL" -ForegroundColor White
Write-Host "   - Cliquez sur 'New +' puis 'PostgreSQL'" -ForegroundColor Gray
Write-Host "   - Nom: vote-db" -ForegroundColor Gray
Write-Host "   - Plan: Free" -ForegroundColor Gray

Write-Host ""
Write-Host "5. ⚙️ Configurer les variables d'environnement" -ForegroundColor White
Write-Host "   Dans votre Web Service, ajoutez:" -ForegroundColor Gray
Write-Host "   - SPRING_PROFILES_ACTIVE = production" -ForegroundColor Gray
Write-Host "   - MAIL_USERNAME = votre_email@gmail.com" -ForegroundColor Gray
Write-Host "   - MAIL_PASSWORD = votre_mot_de_passe_app" -ForegroundColor Gray
Write-Host "   - JWT_SECRET = votre_secret_jwt_tres_long" -ForegroundColor Gray
Write-Host "   - DATABASE_URL = (copié depuis votre base PostgreSQL)" -ForegroundColor Gray

Write-Host ""
Write-Host "6. 🔗 Lier la base de données" -ForegroundColor White
Write-Host "   - Dans votre Web Service, allez dans 'Environment'" -ForegroundColor Gray
Write-Host "   - Cliquez sur 'Link Database'" -ForegroundColor Gray
Write-Host "   - Sélectionnez votre base vote-db" -ForegroundColor Gray

Write-Host ""
Write-Host "=== AVANTAGES DE RENDER ===" -ForegroundColor Green
Write-Host "✅ Interface moderne et intuitive" -ForegroundColor White
Write-Host "✅ Déploiement automatique depuis GitHub" -ForegroundColor White
Write-Host "✅ Base de données PostgreSQL incluse" -ForegroundColor White
Write-Host "✅ SSL gratuit automatique" -ForegroundColor White
Write-Host "✅ Pas de limite de temps comme Heroku" -ForegroundColor White

Write-Host ""
Write-Host "=== URL FINALE ===" -ForegroundColor Green
Write-Host "Votre application sera accessible sur:" -ForegroundColor White
Write-Host "  https://vote-backend.onrender.com" -ForegroundColor Cyan

Write-Host ""
Write-Host "=== COMMANDES GIT ===" -ForegroundColor Yellow
Write-Host "git add ." -ForegroundColor Gray
Write-Host "git commit -m Deploy to Render" -ForegroundColor Gray
Write-Host "git push origin main" -ForegroundColor Gray
Write-Host ""
Write-Host "Le déploiement se fera automatiquement !" -ForegroundColor Green
