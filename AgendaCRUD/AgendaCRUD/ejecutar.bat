@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\Main.java src\AgendaGUI.java src\ArchivoContactos.java src\Contacto.java
if errorlevel 1 (pause & exit /b 1)
java -cp out Main
if errorlevel 1 pause
