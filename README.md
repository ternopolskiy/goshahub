# 🤖 GoshaHub - AI Chat Platform

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange.svg?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen.svg?style=for-the-badge&logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg?style=for-the-badge&logo=postgresql)
![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)

**Современная платформа для работы с множеством AI моделей через единый интерфейс**

[Возможности](#-возможности) • [Архитектура](#-архитектура) • [Установка](#-установка) • [API](#-api-документация) • [Документация](#-документация)

</div>

---

## � О проректе

GoshaHub - это веб-платформа для общения с различными AI моделями (DeepSeek, Grok, Qwen и др.) через OpenRouter API. Проект построен на принципах **Clean Architecture** и **SOLID**, обеспечивая высокую масштабируемость, тестируемость и удобство поддержки.

### 🎯 Ключевые особенности

- **Hexagonal Architecture** - чистое разделение бизнес-логики и инфраструктуры
- **SOLID принципы** - каждый компонент имеет единственную ответственность
- **Реактивное программирование** - streaming ответов через Server-Sent Events
- **Безопасность** - JWT аутентификация, BCrypt хеширование, защита от XSS/CSRF
- **Масштабируемость** - stateless backend, готовность к горизонтальному масштабированию
- **Тестируемость** - unit, integration и property-based тесты

---

## ✨ Возможности

### Для пользователей

- 🤖 **Множество моделей** - DeepSeek R1, Grok 4.1, Qwen3 Coder, GLM-4 и другие
- ⚡ **Streaming ответы** - получайте ответы в реальном времени
- 💾 **История чатов** - все разговоры сохраняются в базе данных
- 🎨 **Системные промпты** - настраивайте поведение AI под свои задачи
- 📤 **Экспорт** - сохраняйте чаты в TXT, MD или JSON
- 📱 **Адаптивный дизайн** - работает на десктопе и мобильных устройствах
- 🌙 **Современный UI** - темная тема с неоновыми акцентами и glassmorphism эффектами

### Для администраторов

- 👥 **Управление пользователями** - просмотр, поиск, изменение ролей, удаление
- 📊 **Статистика** - системная статистика, использование моделей, токены
- 🔧 **Управление моделями** - добавление, приоритизация, включение/отключение
- 📈 **Мониторинг** - отслеживание активности и потребления ресурсов

---

## 🏗️ Архитектура

Проект использует **Hexagonal Architecture (Ports & Adapters)** с четким разделением слоев:

```
src/main/java/com/goshahub/
├── domain/              # 🎯 Бизнес-логика (ядро)
│   ├── model/           # Entities: User, Chat, Message, ModelInfo
│   ├── service/         # Port интерфейсы (репозитории, клиенты)
│   └── exception/       # Доменные исключения
│
├── application/         # 💼 Use-cases и сервисы приложения
│   └── service/         # AuthService, ChatService, MessageService, AdminService
│
├── adapter/             # 🔌 Адаптеры к внешнему миру
│   ├── web/             # REST Controllers и DTOs
│   └── persistence/     # JPA репозитории
│
├── infrastructure/      # 🌐 Внешние интеграции
│   └── openrouter/      # OpenRouter API клиент
│
└── config/              # ⚙️ Конфигурация
    ├── SecurityConfig   # Spring Security + JWT
    ├── DatabaseConfig   # PostgreSQL + Flyway
    └── ...
```

### 🎯 Применение SOLID принципов

#### **S** - Single Responsibility Principle
Каждый класс отвечает за одну задачу:
- `AuthService` - только аутентификация
- `ChatService` - только управление чатами
- `MessageService` - только обработка сообщений

#### **O** - Open/Closed Principle
Расширяемость через интерфейсы:
- `LLMClient` интерфейс → `OpenRouterClient` реализация
- Легко добавить новых провайдеров AI без изменения существующего кода

#### **L** - Liskov Substitution Principle
Все реализации взаимозаменяемы:
- Любая реализация `UserRepository` работает одинаково
- Можно заменить JPA на другую технологию без изменения бизнес-логики

#### **I** - Interface Segregation Principle
Узкие специализированные интерфейсы:
- `ChatRepository` - только операции с чатами
- `MessageRepository` - только операции с сообщениями
- Нет "God Interface" со всеми методами

#### **D** - Dependency Inversion Principle
Зависимости направлены на абстракции:
- Сервисы зависят от интерфейсов, а не от конкретных реализаций
- Легкое тестирование через моки
- Возможность замены реализаций без изменения кода

---

## 🛠️ Технологический стек

### Backend

| Технология | Версия | Назначение |
|-----------|--------|------------|
| **Java** | 21 | Современная версия с новыми возможностями |
| **Spring Boot** | 3.3+ | Фреймворк для создания приложений |
| **Spring Security** | 6.2+ | Аутентификация и авторизация |
| **Spring Data JPA** | 3.2+ | Работа с базой данных |
| **PostgreSQL** | 16 | Реляционная база данных |
| **Flyway** | 10.x | Миграции базы данных |
| **JWT (jjwt)** | 0.12.6 | JSON Web Tokens |
| **BCrypt** | - | Хеширование паролей |
| **WebFlux** | 6.1+ | Реактивное программирование |
| **Lombok** | 1.18+ | Уменьшение boilerplate кода |
| **jqwik** | 1.8.2 | Property-based testing |

### Frontend

- **HTML5** - Семантическая разметка
- **CSS3** - Современные стили с Glassmorphism
- **Vanilla JavaScript** - Без фреймворков
- **Server-Sent Events** - Streaming ответов

### Инфраструктура

- **Maven** - Сборка проекта
- **OpenRouter API** - Доступ к LLM моделям
- **ProxyAPI.ru** - Российский прокси для OpenRouter

---

## 📦 Установка

### Требования

- ☕ Java 21 или выше
- 🐘 PostgreSQL 16
- 📦 Maven 3.8+
- 🔑 API ключ от [ProxyAPI.ru](https://proxyapi.ru/)

### 1. Клонирование репозитория

```bash
git clone https://github.com/ternopolskiy/goshahub.git
cd goshahub
```

### 2. Настройка базы данных

База данных создается **автоматически** при первом запуске! Просто убедитесь, что PostgreSQL запущен.

Если хотите создать вручную:
```sql
CREATE DATABASE goshahub;
```

### 3. Конфигурация

#### Получите API ключи

1. Зарегистрируйтесь на **[ProxyAPI.ru](https://proxyapi.ru/)**
2. Получите API ключи для нужных моделей

#### Создайте файл .env

Создайте файл `.env` в корне проекта:

```env
# Database
DB_USERNAME=postgres
DB_PASSWORD=your_password

# OpenRouter Base URL
OPENROUTER_BASE_URL=https://api.proxyapi.ru/openrouter/v1

# Model-Specific API Keys
# Каждая модель использует свой API ключ на основе провайдера
# Формат: {PROVIDER}_API_KEY где provider извлекается из ID модели

# DeepSeek models (deepseek/*)
DEEPSEEK_API_KEY=your_deepseek_api_key_here

# xAI Grok models (xai/*)
GROK_API_KEY=your_grok_api_key_here
XAI_API_KEY=your_grok_api_key_here

# Qwen models (qwen/*)
QWEN_API_KEY=your_qwen_api_key_here

# ZhipuAI GLM models (zhipuai/*)
GLM_API_KEY=your_glm_api_key_here
ZHIPUAI_API_KEY=your_glm_api_key_here

# Kwaipilot KAT-Coder models (kwaipilot/*)
KAT_API_KEY=your_kat_api_key_here
KWAIPILOT_API_KEY=your_kat_api_key_here

# Default fallback key (используется когда специфичный ключ не найден)
OPENROUTER_API_KEY=your_default_api_key_here

# JWT Secret (минимум 256 бит для HS512)
JWT_SECRET=goshahub-super-secret-key-change-in-production-min-256-bits
```

> **💡 Важно**: Начиная с версии 1.1.0, каждая модель использует свой API ключ! Это позволяет:
> - Использовать разные ключи для разных моделей
> - Избежать проблем с аутентификацией
> - Легко управлять доступом к отдельным моделям

#### Соглашение об именовании API ключей

Система автоматически определяет нужный ключ по имени модели:

| Модель | Переменная окружения |
|--------|---------------------|
| `deepseek/deepseek-r1` | `DEEPSEEK_API_KEY` |
| `xai/grok-4.1-fast` | `XAI_API_KEY` или `GROK_API_KEY` |
| `qwen/qwen3-coder-480b` | `QWEN_API_KEY` |
| `zhipuai/glm-4-plus` | `ZHIPUAI_API_KEY` или `GLM_API_KEY` |

**Fallback механизм**: Если специфичный ключ не найден, используется `OPENROUTER_API_KEY`.

### 4. Сборка и запуск

```bash
# Сборка проекта
mvn clean install

# Запуск приложения
mvn spring-boot:run
```

Или запустите JAR файл:
```bash
java -jar target/goshahub-1.0.0.jar
```

### 5. Доступ к приложению

Откройте браузер:
```
http://localhost:8080
```

---

## 👥 Роли пользователей

### 🔓 Guest (Гость)
- Просмотр главной страницы
- Регистрация и вход

### 👤 User (Пользователь)
- Создание и управление чатами
- Выбор любой доступной модели
- История диалогов
- Экспорт чатов
- Настройка системных промптов
- **Лимит**: 100 сообщений/день (настраивается)

### 👑 Admin (Администратор)
- Все возможности User
- Управление пользователями
- Просмотр статистики
- Управление моделями
- Мониторинг системы

---

## 📚 API Документация

### Аутентификация

#### Регистрация
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "user123",
  "email": "user@example.com",
  "password": "Password123"
}
```

#### Вход
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user123",
  "password": "Password123"
}
```

**Ответ:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "username": "user123",
  "role": "USER"
}
```

### Чаты

#### Получить все чаты
```http
GET /api/chats
Authorization: Bearer {token}
```

#### Создать новый чат
```http
POST /api/chats
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Мой чат",
  "modelId": "deepseek/deepseek-r1",
  "systemPrompt": "Ты полезный ассистент"
}
```

#### Получить сообщения чата
```http
GET /api/chats/{id}/messages
Authorization: Bearer {token}
```

#### Удалить чат
```http
DELETE /api/chats/{id}
Authorization: Bearer {token}
```

### Сообщения

#### Отправить сообщение (SSE Streaming)
```http
POST /api/messages/chats/{chatId}/messages
Authorization: Bearer {token}
Content-Type: application/json

{
  "content": "Привет, как дела?"
}
```

**Ответ** (Server-Sent Events):
```
data: Привет
data: !
data:  Как
data:  дела
data: ?
data: [DONE]
```

### Модели

#### Получить доступные модели
```http
GET /api/models
```

### Админ API (требуется роль ADMIN)

#### Получить всех пользователей
```http
GET /api/admin/users
Authorization: Bearer {admin_token}
```

#### Получить системную статистику
```http
GET /api/admin/statistics/system
Authorization: Bearer {admin_token}
```

#### Получить статистику чатов
```http
GET /api/admin/statistics/chats
Authorization: Bearer {admin_token}
```

#### Получить статистику моделей
```http
GET /api/admin/statistics/models
Authorization: Bearer {admin_token}
```

#### Изменить роль пользователя
```http
PUT /api/admin/users/{id}/role
Authorization: Bearer {admin_token}
Content-Type: application/json

{
  "role": "ADMIN"
}
```

#### Удалить пользователя
```http
DELETE /api/admin/users/{id}
Authorization: Bearer {admin_token}
```

#### Поиск пользователей
```http
GET /api/admin/users/search?query=username
Authorization: Bearer {admin_token}
```

---

## 🗄️ Структура базы данных

```sql
users                    # Пользователи
├── id                   # BIGSERIAL PRIMARY KEY
├── username             # VARCHAR(50) UNIQUE NOT NULL
├── email                # VARCHAR(255) UNIQUE NOT NULL
├── password_hash        # VARCHAR(255) NOT NULL (BCrypt)
├── role                 # VARCHAR(20) CHECK (GUEST, USER, ADMIN)
├── daily_message_limit  # INTEGER DEFAULT 100
├── enabled              # BOOLEAN DEFAULT true
├── created_at           # TIMESTAMP
└── updated_at           # TIMESTAMP

chats                    # Чаты
├── id                   # BIGSERIAL PRIMARY KEY
├── user_id              # BIGINT REFERENCES users(id)
├── model_id             # VARCHAR(100) NOT NULL
├── title                # VARCHAR(255)
├── system_prompt        # TEXT
├── created_at           # TIMESTAMP
└── last_activity_at     # TIMESTAMP

messages                 # Сообщения
├── id                   # BIGSERIAL PRIMARY KEY
├── chat_id              # BIGINT REFERENCES chats(id)
├── role                 # VARCHAR(20) CHECK (USER, ASSISTANT)
├── content              # TEXT NOT NULL
├── token_count          # INTEGER
└── created_at           # TIMESTAMP

model_info               # Информация о моделях
├── id                   # VARCHAR(100) PRIMARY KEY
├── name                 # VARCHAR(255) NOT NULL
├── provider             # VARCHAR(100)
├── context_length       # INTEGER
├── pricing_prompt       # DECIMAL
├── pricing_completion   # DECIMAL
├── priority             # INTEGER DEFAULT 0
├── enabled              # BOOLEAN DEFAULT true
└── last_synced_at       # TIMESTAMP

token_usage              # Статистика использования
├── id                   # BIGSERIAL PRIMARY KEY
├── user_id              # BIGINT REFERENCES users(id)
├── model_id             # VARCHAR(100)
├── token_count          # INTEGER NOT NULL
└── date                 # DATE NOT NULL
```

---

## 🔐 Безопасность

### Реализованные меры защиты

- ✅ **JWT аутентификация** - Stateless токены с истечением срока действия
- ✅ **BCrypt хеширование** - Пароли хешируются с work factor 12
- ✅ **HTTPS ready** - Готовность к работе по защищенному протоколу
- ✅ **CORS конфигурация** - Контроль доступа с разных доменов
- ✅ **XSS защита** - Санитизация пользовательского ввода
- ✅ **SQL Injection защита** - Параметризованные запросы через JPA
- ✅ **Rate limiting** - Ограничение количества запросов
- ✅ **RBAC** - Role-Based Access Control
- ✅ **CSRF защита** - Защита от межсайтовой подделки запросов

### Рекомендации для production

1. **Измените JWT_SECRET** на криптостойкий ключ (минимум 256 бит)
2. **Используйте HTTPS** для всех соединений
3. **Настройте firewall** для ограничения доступа к БД
4. **Включите логирование** всех критичных операций
5. **Регулярно обновляйте** зависимости
6. **Используйте secrets management** для хранения ключей

---

## 🎨 Дизайн

### Цветовая палитра

```css
/* Основные цвета */
--bg-primary: #0d1117;      /* Основной фон */
--bg-secondary: #161b22;    /* Карточки/панели */
--text-primary: #e6edf3;    /* Основной текст */
--text-secondary: #8b949e;  /* Второстепенный текст */

/* Акцентные цвета */
--accent: #00f5ff;          /* Неоновый циан */
--success: #238636;         /* Успех */
--error: #f85149;           /* Ошибка */
--border: #30363d;          /* Границы */
```

### UI/UX особенности

- 🌙 **Темная тема** - GitHub Dark стиль
- ✨ **Glassmorphism** - Полупрозрачные карточки с blur эффектом
- 🎭 **Плавные анимации** - Transitions 200-300ms
- 💫 **Micro-interactions** - Hover эффекты, scale, brightness
- 📱 **Mobile-first** - Адаптивный дизайн для всех устройств
- ⌨️ **Keyboard shortcuts** - Быстрый доступ к функциям
- 🔄 **Loading states** - Skeleton loading, typing indicators
- 🎯 **Toast notifications** - Ненавязчивые уведомления

---

## 🧪 Тестирование

### Запуск тестов

```bash
# Все тесты
mvn test

# Только unit тесты
mvn test -Dtest=*Test

# Только integration тесты
mvn test -Dtest=*IT

# Property-based тесты
mvn test -Dtest=*PropertyTest
```

### Покрытие тестами

- ✅ **Unit тесты** - Тестирование отдельных компонентов
- ✅ **Integration тесты** - Тестирование взаимодействия компонентов
- ✅ **Property-based тесты** - Тестирование свойств с jqwik
- ✅ **API тесты** - Тестирование REST endpoints

### Примеры тестов

```java
// Unit Test
@Test
void shouldAuthenticateUser() {
    // Arrange
    User user = createTestUser();
    when(userRepository.findByUsername("test")).thenReturn(Optional.of(user));
    
    // Act
    String token = authService.login("test", "password");
    
    // Assert
    assertThat(token).isNotNull();
}

// Property-Based Test
@Property(tries = 100)
void apiKeyResolutionFollowsNamingConvention(
    @ForAll("validProviders") String provider,
    @ForAll("modelSuffixes") String modelSuffix) {
    
    String modelId = provider + "/" + modelSuffix;
    String expectedKey = provider.toUpperCase() + "_API_KEY";
    
    assertThat(resolver.resolveApiKey(modelId))
        .isEqualTo(environment.getProperty(expectedKey));
}
```

---

## 🚀 Развертывание

### Docker (рекомендуется)

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/goshahub-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# Сборка образа
docker build -t goshahub:latest .

# Запуск контейнера
docker run -d \
  -p 8080:8080 \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=password \
  -e DEEPSEEK_API_KEY=your_key \
  --name goshahub \
  goshahub:latest
```

### Systemd Service (Linux)

```ini
[Unit]
Description=GoshaHub Application
After=syslog.target network.target

[Service]
User=goshahub
WorkingDirectory=/opt/goshahub
ExecStart=/usr/bin/java -jar /opt/goshahub/goshahub-1.0.0.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl enable goshahub
sudo systemctl start goshahub
sudo systemctl status goshahub
```

### Apache Reverse Proxy

```apache
<VirtualHost *:80>
    ServerName goshahub.example.com
    
    ProxyPreserveHost On
    ProxyPass / http://localhost:8080/
    ProxyPassReverse / http://localhost:8080/
    
    # WebSocket support для SSE
    RewriteEngine on
    RewriteCond %{HTTP:Upgrade} websocket [NC]
    RewriteCond %{HTTP:Connection} upgrade [NC]
    RewriteRule ^/?(.*) "ws://localhost:8080/$1" [P,L]
</VirtualHost>
```

---

## 🔧 Troubleshooting

### Проблемы с API ключами

**Ошибка: "No API key configured for model"**

✅ Решение:
1. Проверьте файл `.env` в корне проекта
2. Убедитесь, что переменная `{PROVIDER}_API_KEY` установлена
3. Перезапустите приложение

**Ошибка: "Authentication failed for model"**

✅ Решение:
1. Проверьте правильность API ключа
2. Убедитесь, что ключ активен
3. Проверьте доступ к выбранной модели

### Проблемы с базой данных

**Ошибка: "Connection refused"**

✅ Решение:
1. Убедитесь, что PostgreSQL запущен
2. Проверьте `DB_USERNAME` и `DB_PASSWORD`
3. Проверьте доступность порта 5432

### Проблемы с админ-панелью

**Ошибка 403: Access Denied**

✅ Решение:
1. Убедитесь, что пользователь имеет роль ADMIN
2. Перелогиньтесь для обновления JWT токена
3. Проверьте роль в БД: `SELECT username, role FROM users;`

---

## 📖 Документация

### Дополнительные материалы

- 📘 [Архитектура проекта](docs/ARCHITECTURE.md)
- 🔐 [Руководство по безопасности](docs/SECURITY.md)
- 🚀 [Руководство по развертыванию](docs/DEPLOYMENT.md)
- 🧪 [Руководство по тестированию](docs/TESTING.md)
- 🎨 [Гайд по дизайну](docs/DESIGN.md)

### Полезные ссылки

- [OpenRouter API Documentation](https://openrouter.ai/docs)
- [ProxyAPI.ru](https://proxyapi.ru/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

---

## 🤝 Вклад в проект

Contributions are welcome! Если вы хотите внести свой вклад:

1. Fork проекта
2. Создайте feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit изменения (`git commit -m 'Add some AmazingFeature'`)
4. Push в branch (`git push origin feature/AmazingFeature`)
5. Откройте Pull Request

### Правила для контрибьюторов

- Следуйте SOLID принципам
- Пишите тесты для нового кода
- Обновляйте документацию
- Используйте conventional commits

---

## 📝 Лицензия

Этот проект лицензирован под MIT License - см. файл [LICENSE](LICENSE) для деталей.

---

## 👨‍💻 Автор

Создано с ❤️ для изучения современных практик разработки на Java

### Контакты

- 📧 Email: georg137ternopol@gmail.com
- 🐙 GitHub: [@ternopolskiy](https://github.com/ternopolskiy)

---

## 🙏 СПАСИБО ЧТО ОНИ СУЩЕСТВУЮТ

- [OpenRouter](https://openrouter.ai/) - за предоставление доступа к AI моделям
- [ProxyAPI.ru](https://proxyapi.ru/) - за российский прокси
- [Spring Team](https://spring.io/) - за отличный фреймворк
- Все контрибьюторы проекта

---

## 📊 Статистика проекта

![GitHub stars](https://img.shields.io/github/stars/ternopolskiy/goshahub?style=social)
![GitHub forks](https://img.shields.io/github/forks/ternopolskiy/goshahub?style=social)
![GitHub issues](https://img.shields.io/github/issues/ternopolskiy/goshahub)
![GitHub pull requests](https://img.shields.io/github/issues-pr/ternopolskiy/goshahub)

---

<div align="center">

**⭐ Если проект был полезен, поставьте звезду на GitHub! ⭐**

Made with ☕ and 💻

</div>
