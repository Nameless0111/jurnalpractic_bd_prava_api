# Примеры тестирования API

## 1. Получение JWT токена

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Ответ:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "admin"
}
```

## 2. Использование токена для доступа к API

```bash
# Получить всех студентов
curl -X GET http://localhost:8080/api/students \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"

# Создать нового студента
curl -X POST http://localhost:8080/api/students \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Иван",
    "lastName": "Иванов",
    "firstName": "Иванович"
  }'

# Получить студента по ID
curl -X GET http://localhost:8080/api/students/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"

# Асинхронное получение студентов
curl -X GET http://localhost:8080/api/async/students \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## 3. Проверка валидности токена

```bash
curl -X GET http://localhost:8080/api/auth/validate \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## 4. Тестирование через Postman

1. Создайте новый запрос POST на `http://localhost:8080/api/auth/login`
2. В Body выберите raw -> JSON и введите:
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }```
3. Отправьте запрос и скопируйте `accessToken` из ответа
4. Создайте новый запрос GET на `http://localhost:8080/api/students`
5. В Headers добавьте: `Authorization: Bearer YOUR_TOKEN_HERE`
6. Отправьте запрос

## 5. Swagger UI

Откройте в браузере: `http://localhost:8080/swagger-ui.html`

1. Нажмите "Authorize" в правом верхнем углу
2. Введите: `Bearer YOUR_JWT_TOKEN_HERE`
3. Теперь можете тестировать все API endpoints
