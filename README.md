# Todo API

REST API do zarządzania zadaniami, napisane w Spring Boot.

## Technologie
- Java 21
- Spring Boot 4 (Web, Data JPA, Validation)
- PostgreSQL
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, AssertJ (testy)

## Uruchomienie
1. Uruchom PostgreSQL i utwórz bazę danych.
2. Uzupełnij dane połączenia w `src/main/resources/application.properties`.
3. Uruchom aplikację: `./mvnw spring-boot:run`
4. API będzie dostępne pod adresem `http://localhost:8080/api/tasks`.

## Dokumentacja API
Po uruchomieniu aplikacji dokumentacja jest dostępna pod adresami:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Specyfikacja OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

W Swagger UI możesz przeglądać wszystkie endpointy i wysyłać zapytania bezpośrednio z przeglądarki.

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

### Przykład: edycja zadania
```json
{
  "title": "Umyć samochód",
  "description": "Przed weekendem, razem z odkurzaniem",
  "priority": "MEDIUM",
  "completed": true
}
```

## Obsługa błędów
Wszystkie błędy zwracane są w jednolitym formacie:
```json
{
  "status": 400,
  "message": "title: Tytuł jest wymagany.",
  "timeStamp": "2026-12-06T12:00:00"
}
```

- `400` – błędne dane (walidacja lub nieprawidłowy format JSON)
- `404` – nie znaleziono zadania lub użytkownika

## Testy
Uruchomienie wszystkich testów:
```bash
./mvnw test
```

Projekt zawiera testy jednostkowe warstwy serwisowej (`TaskService`), które działają
bez bazy danych – repozytoria są zastąpione mockami (Mockito).

> Test `TodoApiApplicationTests` uruchamia pełny kontekst Springa i wymaga działającej bazy PostgreSQL.

## Plany rozwoju
- [x] Dokumentacja API (Swagger)
- [x] Testy jednostkowe i integracyjne
- [ ] Logowanie użytkowników (Spring Security + JWT)
- [ ] Docker
