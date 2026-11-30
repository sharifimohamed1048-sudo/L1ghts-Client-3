@echo off
REM Voraussetzung: JDK 25 und Gradle 9.4+ im PATH (java -version / gradle -v pruefen)
gradle build
echo.
echo Fertige JAR: build\libs\  (die Datei OHNE "-sources" in den mods-Ordner legen)
pause
