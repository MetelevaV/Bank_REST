# ЭТАП 1: Сборка (Build)
# Используем проверенный образ Maven с JDK 21
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Копируем настройки проекта
COPY pom.xml .

# Загружаем зависимости (кэшируем этот слой)
RUN mvn dependency:go-offline -B

# Копируем исходный код
COPY src ./src

# Собираем JAR
RUN mvn clean package -DskipTests

# ЭТАП 2: Запуск (Runtime)
# Используем легковесный образ только с JRE 21 (без инструментов компиляции)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Копируем результат сборки из предыдущего этапа
COPY --from=build /app/target/*.jar app.jar

# Открываем порт
EXPOSE 8080

# Запуск
ENTRYPOINT ["java", "-jar", "app.jar"]