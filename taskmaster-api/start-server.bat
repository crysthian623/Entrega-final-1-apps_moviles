@echo off
echo ========================================
echo   Iniciando TaskMaster API Server
echo ========================================
echo.
echo Verificando Node.js...
node --version
echo.
echo Iniciando servidor en http://localhost:3000
echo El servidor estara disponible en 10.0.2.2:3000 para el emulador
echo.
echo Presiona Ctrl+C para detener el servidor
echo.
node server.js

