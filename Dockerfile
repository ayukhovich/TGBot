# Используем официальный образ OpenJDK 17
FROM eclipse-temurin:17-jdk-alpine AS build

# Устанавливаем рабочую директорию
WORKDIR /app

# Копируем файлы Maven
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Делаем mvnw исполняемым
RUN chmod +x mvnw

# Скачиваем зависимости (отдельный слой для кэширования)
RUN ./mvnw dependency:go-offline -B

# Копируем исходный код
COPY src src

# Собираем приложение
RUN ./mvnw package -DskipTests

# Финальный образ
FROM eclipse-temurin:17-jdk-alpine

# Устанавливаем рабочую директорию
WORKDIR /app

# Создаем пользователя (для Alpine используется другой синтаксис)
RUN addgroup -g 1001 appgroup && \
    adduser -u 1001 -G appgroup -s /bin/sh -D appuser

# Копируем JAR файл из стадии сборки
COPY --from=build /app/target/*.jar app.jar

# Даем права на файл
RUN chown appuser:appgroup app.jar

# Переключаемся на непривилегированного пользователя
USER appuser

# Открываем порт
EXPOSE 8080

# Команда для запуска
ENTRYPOINT ["java", "-jar", "app.jar"]