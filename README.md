# Todo API

REST API do zarządzania zadaniami, napisane w Spring Boot.

## Technologie
- Java 21
- Spring Boot (Web, Data JPA, Validation)
- PostgreSQL
- Lombok

## Uruchomienie
1. Uruchom PostgreSQL i utwórz bazę danych.
2. Uzupełnij dane połączenia w `src/main/resources/application.properties`.
3. Uruchom aplikację: `./mvnw spring-boot:run`
4. API będzie dostępne pod adresem `http://localhost:8080/api/tasks`.

## Endpointy

| Metoda | Adres | Opis |
|---|---|---|
| GET | `/api/tasks` | Lista wszystkich zadań |
| GET | `/api/tasks/{id}` | Jedno zadanie |
| POST | `/api/tasks` | Utworzenie zadania |
| PUT | `/api/tasks/{id}` | Edycja zadania |
| DELETE | `/api/tasks/{id}` | Usunięcie zadania |

### Przykład: utworzenie zadania
```json
{
  "title": "Umyć samochód",
  "description": "Przed weekendem",
  "priority": "HIGH",
  "createdById": 1
}
```

## Obsługa błędów
- `400` – błędne dane (walidacja lub nieprawidłowy format JSON)
- `404` – nie znaleziono zadania lub użytkownika

## Plany rozwoju
- [ ] Dokumentacja API (Swagger)
- [ ] Testy jednostkowe i integracyjne
- [ ] Logowanie użytkowników (Spring Security + JWT)
- [ ] Docker
