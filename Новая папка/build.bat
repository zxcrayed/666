@echo off
rem Нужны JDK 17 и Gradle 8.1.1 в PATH (https://gradle.org/releases/)
gradle build --no-daemon
echo Готово: jar лежит в build\libs\
pause
