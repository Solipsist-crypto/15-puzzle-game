#!/bin/bash
# Скрипт для компіляції та запуску гри П'ятнашки

echo "===================================="
echo "  Компіляція гри П'ятнашки"
echo "===================================="

# Перевіряємо наявність директорії bin
if [ ! -d "bin" ]; then
    echo "Створення директорії bin..."
    mkdir bin
fi

# Перевіряємо наявність директорії lib
if [ ! -d "lib" ]; then
    echo "ПОМИЛКА: Директорія lib не знайдена!"
    echo "Будь ласка, завантажте необхідні бібліотеки в папку lib"
    exit 1
fi

# Перевіряємо наявність SQLite драйвера
if [ ! -f "lib/sqlite-jdbc-3.45.0.0.jar" ]; then
    echo "ПОМИЛКА: SQLite JDBC драйвер не знайдено!"
    echo "Завантажте sqlite-jdbc-3.45.0.0.jar в папку lib"
    exit 1
fi

echo "Компіляція Java файлів..."
javac -encoding UTF-8 -d bin -cp "lib/sqlite-jdbc-3.45.0.0.jar" src/model/*.java src/database/*.java src/view/*.java src/controller/*.java || {
    echo "ПОМИЛКА: Компіляція не вдалася!"
    exit 1
}

if [ -d "test" ]; then
    echo "Компіляція тестів..."
    javac -encoding UTF-8 -d bin -cp "lib/sqlite-jdbc-3.45.0.0.jar:bin" test/*.java || {
        echo "ПОМИЛКА: Компіляція тестів не вдалася!"
        exit 1
    }
fi

echo "Компіляція успішна!"
echo ""
echo "===================================="
echo "  Запуск гри"
echo "===================================="
echo ""

# Запускаємо програму з усіма необхідними бібліотеками
java -cp "bin:lib/sqlite-jdbc-3.45.0.0.jar:lib/slf4j-api-2.0.9.jar:lib/slf4j-simple-2.0.9.jar" controller.Main
