@echo off
echo ========================================
echo   SISTEMA DE GERENCIAMENTO DE PRODUTOS
echo   BD Cursor - Interface Grafica
echo ========================================
echo.

echo Compilando e executando a interface grafica...
echo.

call mvnw.cmd clean compile javafx:run

echo.
echo Pressione qualquer tecla para sair...
pause > nul 