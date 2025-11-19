Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Iniciando TaskMaster API Server" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Verificando Node.js..." -ForegroundColor Yellow
node --version
Write-Host ""
Write-Host "Iniciando servidor en http://localhost:3000" -ForegroundColor Green
Write-Host "El servidor estara disponible en 10.0.2.2:3000 para el emulador" -ForegroundColor Green
Write-Host ""
Write-Host "Presiona Ctrl+C para detener el servidor" -ForegroundColor Yellow
Write-Host ""
node server.js

