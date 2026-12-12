# Todo API

REST API do zarządzania zadaniami, napisane w Spring Boot.

## Technologie
- Java 21
- Spring Boot 4 (Web, Data JPA, Validation)
- PostgreSQL 16 (Docker Compose)
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, AssertJ (testy)

## Uruchomienie

### Wymagania
- Java 21
- Docker (np. Docker Desktop)

### Kroki
1. Uruchom bazę danych:
   ```bash
   docker compose up -d
   ```
   PostgreSQL wystartuje w kontenerze `todo-db` na porcie `5433`.
2. Uruchom aplikację:
   ```bash
   ./mvnw spring-boot:run
   ```
3. API będzie dostępne pod adresem `http://localhost:8080/api/tasks`.

Zatrzymanie bazy (dane zostają zachowane):
```bash
docker compose stop
```

> **Uwaga:** API nie ma jeszcze endpointu do tworzenia użytkowników. Przed utworzeniem
> pierwszego zadania dodaj użytkownika ręcznie (po pierwszym uruchomieniu aplikacji,
> gdy tabele już istnieją):
> ```bash
> docker exec -it todo-db psql -U todo -d todo_db -c \
>   "INSERT INTO users (first_name, last_name, email, created_at, updated_at) VALUES ('Jan', 'Nowak', 'jan@example.com', now(), now());"
> ```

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
  "status": 404,
  "message": "Nie znaleziono zadania o id: 999",
  "timestamp": "2026-12-10T12:00:00"
}
```

Przy błędach walidacji odpowiedź zawiera dodatkowo pole `errors` z komunikatem dla każdego pola:
```json
{
  "status": 400,
  "message": "Błąd walidacji danych.",
  "errors": {
    "title": "Tytuł jest wymagany.",
    "priority": "Proszę zaznaczyć priorytet."
  },
  "timestamp": "2026-12-10T12:00:00"
}
```

- `400` – błędne dane (walidacja, nieprawidłowy format JSON lub parametru w adresie)
- `404` – nie znaleziono zadania, użytkownika lub adresu
- `405` – metoda HTTP nieobsługiwana dla danego adresu (dozwolone metody w nagłówku `Allow`)
- `406` – odpowiedź nie może zostać zwrócona w formacie żądanym w nagłówku `Accept`
- `409` – operacja narusza spójność danych (np. duplikat unikalnej wartości)
- `415` – nieobsługiwany format danych w żądaniu (wymagany `Content-Type: application/json`)
- `500` – nieoczekiwany błąd serwera (szczegóły trafiają do logów aplikacji)

Komunikaty dla błędów zgłaszanych przez Spring MVC (405, 406, 415, nieprawidłowy JSON,
nieznany adres) znajdują się w pliku `src/main/resources/messages.properties`.

## Testy
Uruchomienie wszystkich testów:
```bash
./mvnw test
```

Projekt zawiera testy jednostkowe warstwy serwisowej (`TaskService`), które działają
bez bazy danych – repozytoria są zastąpione mockami (Mockito).

> Test `TodoApiApplicationTests` uruchamia pełny kontekst Springa i wymaga działającej
> bazy danych (`docker compose up -d`).

## Plany rozwoju
- [x] Dokumentacja API (Swagger)
- [x] Testy jednostkowe
- [x] Docker Compose dla bazy danych
- [x] Spójna obsługa wszystkich błędów (własne wyjątki, błąd 500)
- [ ] Testy integracyjne
- [ ] Migracje bazy danych (Flyway)
- [ ] Paginacja i filtrowanie zadań
- [ ] Endpointy do zarządzania użytkownikami
- [ ] Logowanie użytkowników (Spring Security + JWT)
- [ ] Dockerfile dla aplikacji
