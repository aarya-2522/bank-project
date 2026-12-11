# 🏦 BankEase — Real-Time Bank Token Management System

A Spring Boot project demonstrating:

- Spring Boot + Maven
- Spring MVC / REST APIs
- Thymeleaf UI
- WebSocket (STOMP + SockJS)
- Java Collections (`Queue`, `Map`, `List`)
- OOP and Encapsulation
- Enum
- File Handling (`BufferedReader`, `BufferedWriter`)
- Multithreading concept through synchronized shared-state operations
- `synchronized` for safe token assignment
- Lambda + Stream API
- Exception Handling
- Three separate UIs inside one application

## Requirements

- Java 17
- Maven 3.9+
- GitHub Codespaces or local VS Code

## Run

```bash
./mvnw spring-boot:run
```

If Maven wrapper is unavailable:

```bash
mvn spring-boot:run
```

Open:

- Customer: `/customer`
- Counter: `/counter`
- Customer Display: `/display`
- Admin: `/admin`

## Demo

1. Open `/customer` and generate 2–3 tokens.
2. Open `/counter` in another tab.
3. Select Counter 1 and click **Call Next Token**.
4. Open `/display` in a third tab.
5. The active token appears automatically through WebSocket.
6. Click **Complete** and call the next token.
7. Use Counter 2/3 to demonstrate multiple counters.
8. Open `/admin` to view token statistics and logs.

## Data persistence

Token data is stored in `tokens.txt` in the project root.

Format:

```text
101|Customer Name|Service|WAITING|0
102|Customer Name|Service|PROCESSING|1
```

## Architecture

```text
Customer UI ───────┐
Counter UI ────────┼──> Spring Boot ──> TokenService ──> tokens.txt
Display UI <────────┼──── WebSocket <──────┘
Admin UI ──────────┘
```

## Important interview points

### Why Queue?
The waiting line follows FIFO: first customer in, first customer served.

### Why synchronized?
Two counters may request the next token at almost the same time. Synchronization protects the shared queue operation so one token cannot be assigned twice.

### Why WebSocket?
The display screen receives token updates immediately without repeatedly refreshing the page.

### Why file handling?
This version demonstrates persistence without requiring a database. A production system would normally use a database and stronger concurrency controls.

### Why one application with three UIs?
A single Spring Boot backend can serve multiple role-based pages. Customer, Counter, Display and Admin are different views of the same application and share the same token service.

## Note about external WebSocket client libraries

The UI loads SockJS and STOMP client scripts from jsDelivr at runtime. If your environment blocks external CDN access, download the corresponding client libraries and place them under `src/main/resources/static/js/`.
