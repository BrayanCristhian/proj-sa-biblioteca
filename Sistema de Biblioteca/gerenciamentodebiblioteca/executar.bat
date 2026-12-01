@echo off
cd /d "%~dp0"
echo Iniciando Sistema de Biblioteca no terminal...
mvn compile exec:java
pause
