#!/bin/sh
# Нужны JDK 17 и Gradle 8.1.1 в PATH
gradle build --no-daemon && echo "Готово: jar в build/libs/"
