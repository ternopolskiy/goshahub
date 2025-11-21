# ⚡ GoshaHub - Quick Start Guide

Быстрое руководство для запуска проекта за 5 минут!

## 📋 Что нужно установить

1. **Java 21** - [Скачать](https://www.oracle.com/java/technologies/downloads/#java21)
2. **PostgreSQL 16** - [Скачать](https://www.postgresql.org/download/)
3. **Maven 3.8+** - [Скачать](https://maven.apache.org/download.cgi)

## 🚀 Запуск за 5 шагов

### Шаг 1: Клонируйте репозиторий

```bash
git clone https://github.com/yourusername/goshahub.git
cd goshahub
```

### Шаг 2: Запустите PostgreSQL

**Windows (XAMPP):**
- Откройте XAMPP Control Panel
- Нажмите "Start" для PostgreSQL

**Linux:**
```bash
sudo systemctl start postgresql
```

**macOS:**
```bash
brew services start postgresql
```

### Шаг 3: Настройте конфигурацию

Создайте файл `.env` или отредактируйте `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    username: postgres      # Ваш username
    password: 1111          # Ваш пароль

openrouter:
  api-key: your_api_key_here  # Ваш OpenRouter API ключ
```

**Где взять OpenRouter API ключ?**
1. Зарегистрируйтесь на [OpenRouter.ai](https://openrouter.ai/)
2. Перейдите в Settings → API Keys
3. Создайте новый ключ

### Шаг 4: Соберите проект

```bash
mvn clean install
```


Это займет 1-2 минуты при первом запуске.

### Шаг 5: Запустите приложение

```bash
mvn spring-boot:run
```

Дождитесь сообщения:
```
Started Application in X.XXX seconds
```

## 🎉 Готово!

Откройте браузер и перейдите по адресу:

```
http://localhost:8080
```

## 📝 Первые шаги

### 1. Зарегистрируйтесь

- Нажмите "Войти" на главной странице
- Перейдите на вкладку "Регистрация"
- Заполните форму:
  - Username: минимум 3 символа
  - Email: валидный email
  - Password: минимум 8 символов, включая заглавную букву и цифру

### 2. Создайте первый чат

- После входа нажмите "+ Новый чат"
- Выберите AI модель (например, DeepSeek R1)
- Введите название чата
- (Опционально) Добавьте системный промпт
- Нажмите "Создать"

### 3. Начните общение

- Введите сообщение в поле ввода
- Нажмите "Отправить" или Enter
- Наблюдайте за streaming ответом в реальном времени!

## 🔧 Troubleshooting

### Проблема: "Port 8080 already in use"

**Решение 1:** Остановите процесс на порту 8080
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/macOS
lsof -ti:8080 | xargs kill -9
```

**Решение 2:** Измените порт в `application.yml`
```yaml
server:
  port: 8081
```

### Проблема: "Could not connect to database"

**Проверьте:**
1. PostgreSQL запущен
2. Username и password правильные
3. База данных создастся автоматически, не нужно создавать вручную

**Тест подключения:**
```bash
psql -U postgres -h localhost
```

### Проблема: "OpenRouter API error"

**Проверьте:**
1. API ключ правильный
2. Есть интернет соединение
3. OpenRouter API доступен

### Проблема: "Maven build failed"

**Решение:**
```bash
# Очистите Maven кэш
mvn clean

# Обновите зависимости
mvn dependency:purge-local-repository

# Пересоберите
mvn clean install
```

## 📚 Что дальше?

### Изучите документацию

- [README.md](README.md) - Полное описание проекта
- [API.md](API.md) - API документация
- [DEPLOYMENT.md](DEPLOYMENT.md) - Развертывание на сервере

### Попробуйте функции

- ✅ Создайте несколько чатов с разными моделями
- ✅ Настройте системные промпты
- ✅ Экспортируйте чат
- ✅ Проверьте историю сообщений

### Для разработчиков

- Изучите архитектуру в [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)
- Прочитайте [CONTRIBUTING.md](CONTRIBUTING.md)
- Посмотрите код в `src/main/java/com/goshahub/`

## 🎯 Полезные команды

```bash
# Запуск приложения
mvn spring-boot:run

# Сборка JAR файла
mvn clean package

# Запуск JAR
java -jar target/goshahub-1.0.0.jar

# Запуск тестов
mvn test

# Проверка стиля кода
mvn checkstyle:check

# Просмотр зависимостей
mvn dependency:tree
```

## 🌐 Доступные URL

- **Главная страница**: http://localhost:8080
- **Вход/Регистрация**: http://localhost:8080/login.html
- **Чат**: http://localhost:8080/chat.html
- **API**: http://localhost:8080/api
- **Health Check**: http://localhost:8080/actuator/health

## 💡 Советы

### Для разработки

1. **Hot Reload**: Используйте Spring Boot DevTools
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
</dependency>
```

2. **Debug Mode**: Запустите с debug
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

3. **Логи**: Увеличьте уровень логирования
```yaml
logging:
  level:
    com.goshahub: DEBUG
```

### Для production

1. Используйте production profile
2. Настройте SSL
3. Измените JWT secret
4. Настройте backup БД

См. [DEPLOYMENT.md](DEPLOYMENT.md) для деталей.

## 🆘 Нужна помощь?

- 📖 Читайте [README.md](README.md)
- 🐛 Создайте [Issue](https://github.com/yourusername/goshahub/issues)
- 💬 Задайте вопрос в [Discussions](https://github.com/yourusername/goshahub/discussions)

## ✅ Checklist первого запуска

- [ ] Java 21 установлена
- [ ] PostgreSQL установлен и запущен
- [ ] Maven установлен
- [ ] Репозиторий клонирован
- [ ] Конфигурация настроена
- [ ] Проект собран (`mvn clean install`)
- [ ] Приложение запущено (`mvn spring-boot:run`)
- [ ] Браузер открыт на http://localhost:8080
- [ ] Регистрация пройдена
- [ ] Первый чат создан
- [ ] Первое сообщение отправлено

---

**Поздравляем! Вы запустили GoshaHub!** 🎉

Приятного использования! 🚀
