# user-service-v2

### Учебный сервис пользователей

## Настройки

1. Создать пустую базу PostgreSQL. Таблицы и тестовые пользователи создадутся при запуске. Если имя или адрес другие, указать их в 'DB_URL'. 
2. Задать переменные окружения:
- `DB_PASSWORD` - пароль базы (обязательно)
- `DB_USER` - пользователь (по умолчанию `postgres`)
- `DB_URL` - адрес базы (по умолчанию `jdbc:postgresql://localhost:5432/user_api_v2`)

Значения по умолчанию лежат в 'src/main/resources/application.conf'.

## Запуск

В IDEA: Edit Configuration → Application -> Environment variables.
Потом запустить 'Application'.