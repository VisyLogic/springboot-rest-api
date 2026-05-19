# Spring Boot REST API

A Spring Boot 3.2 REST API with full CRUD, bulk async operations, and hands-on Java concurrency demos — all containerised with Docker.

---

## Table of Contents

- [Project Structure](#project-structure)
- [Technologies](#technologies)
- [Building & Running](#building--running)
  - [Docker (recommended)](#docker-recommended)
  - [Local (Maven)](#local-maven)
- [API Endpoints](#api-endpoints)
  - [User CRUD](#user-crud)
  - [Bulk Async Operations](#bulk-async-operations)
  - [Concurrency Demos](#concurrency-demos)
- [Threading Architecture](#threading-architecture)
- [Docker Architecture](#docker-architecture)
- [Interactive Docs](#interactive-docs)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

---

## Project Structure

```
my-project/
├── Dockerfile                        # Multi-stage build (Maven → JRE)
├── docker-compose.yml                # Single-service compose config
├── .dockerignore                     # Excludes target/, .idea/, docs
├── pom.xml
└── src/main/java/com/example/
    ├── Application.java              # @SpringBootApplication @EnableAsync
    ├── component/
    │   └── DataInitializer.java      # Seeds 4 sample users on startup
    ├── config/
    │   └── AsyncConfig.java          # ThreadPoolTaskExecutor (core=4, max=10)
    ├── controller/
    │   ├── UserController.java       # CRUD — /api/users
    │   ├── BulkUserController.java   # Async bulk — /api/users/bulk
    │   └── ConcurrencyController.java# Concurrency demos — /api/concurrency
    ├── model/
    │   ├── User.java                 # JPA entity
    │   ├── BulkOperationResult.java  # Bulk op response wrapper
    │   └── ConcurrencyResult.java    # Concurrency demo response wrapper
    ├── repository/
    │   └── UserRepository.java       # Spring Data JPA
    └── service/
        ├── UserService.java          # CRUD business logic
        ├── AsyncUserService.java     # @Async methods returning CompletableFuture
        └── ConcurrencyDemoService.java # AtomicInteger, ReentrantLock, Semaphore…
```

---

## Technologies

| Technology | Version | Purpose |
|---|---|---|
| Spring Boot | 3.2.0 | Application framework |
| Spring Data JPA | — | ORM / database access |
| H2 | 2.2.224 | In-memory database |
| Lombok | — | Boilerplate reduction |
| SpringDoc OpenAPI | 2.1.0 | Swagger UI + OpenAPI 3 |
| Maven | 3.9+ | Build tool |
| Java | 17 | Language / runtime |
| Docker | 24+ | Containerisation |
| Docker Compose | 2+ | Container orchestration |

---

## Building & Running

### Docker (recommended)

**Prerequisites:** Docker Desktop running.

```bash
# Build image and start container
docker compose up --build

# Run in background
docker compose up -d --build

# View live logs
docker logs -f springboot-rest-api

# Stop and remove container
docker compose down
```

The first build downloads base images (~700 MB). Subsequent builds reuse cached layers and are much faster.

### Local (Maven)

**Prerequisites:** Java 17, Maven 3.6+.

```bash
# Compile and package
mvn clean package -DskipTests

# Run
mvn spring-boot:run

# Or run the fat JAR directly
java -jar target/springboot-rest-api-1.0.0.jar
```

---

## API Endpoints

All endpoints are available at `http://localhost:8080`.  
Full interactive docs: **http://localhost:8080/swagger-ui.html**

---

### User CRUD

Base path: `/api/users`

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/users` | Get all users |
| `GET` | `/api/users/{id}` | Get user by ID |
| `GET` | `/api/users/email/{email}` | Get user by email |
| `POST` | `/api/users` | Create a new user |
| `PUT` | `/api/users/{id}` | Update an existing user |
| `DELETE` | `/api/users/{id}` | Delete a user |

**Request body (POST / PUT):**
```json
{
  "name": "Alice Smith",
  "email": "alice@example.com",
  "phone": "1234567890",
  "address": "123 Main St, Springfield"
}
```

**curl examples:**

```bash
# Get all users
curl http://localhost:8080/api/users

# Get by ID
curl http://localhost:8080/api/users/1

# Create
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Smith","email":"alice@example.com","phone":"1234567890","address":"123 Main St"}'

# Update
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Updated","email":"alice.new@example.com","phone":"9999999999","address":"456 Oak Ave"}'

# Delete
curl -X DELETE http://localhost:8080/api/users/1
```

---

### Bulk Async Operations

Base path: `/api/users/bulk`  
All bulk endpoints run each item on a separate thread from the pool and wait for all results with `CompletableFuture.allOf()`.

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/users/bulk` | Create multiple users in parallel |
| `GET` | `/api/users/bulk/fetch?ids=1,2,3` | Fetch multiple users in parallel |
| `DELETE` | `/api/users/bulk?ids=1,2,3` | Delete multiple users in parallel |

**curl examples:**

```bash
# Bulk create
curl -X POST http://localhost:8080/api/users/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {"name":"User A","email":"a@example.com","phone":"1111111111","address":"Addr A"},
    {"name":"User B","email":"b@example.com","phone":"2222222222","address":"Addr B"},
    {"name":"User C","email":"c@example.com","phone":"3333333333","address":"Addr C"}
  ]'

# Bulk fetch
curl "http://localhost:8080/api/users/bulk/fetch?ids=1,2,3"

# Bulk delete
curl -X DELETE "http://localhost:8080/api/users/bulk?ids=1,2,3"
```

**Response shape:**
```json
{
  "succeeded": [
    { "id": 1, "name": "User A", "email": "a@example.com", "phone": "1111111111", "address": "Addr A" }
  ],
  "failed": [],
  "total": 3,
  "successCount": 3,
  "failureCount": 0,
  "processingTimeMs": 87
}
```

---

### Concurrency Demos

Base path: `/api/concurrency`  
Every response includes an `explanation` field describing exactly which Java API was called and why it is thread-safe.

#### 1. AtomicInteger — lock-free counter

| Method | Path | What it shows |
|---|---|---|
| `POST` | `/api/concurrency/counter/increment` | `incrementAndGet()` — atomic +1, no lock |
| `GET` | `/api/concurrency/counter` | `get()` — volatile read |
| `POST` | `/api/concurrency/counter/reset` | `getAndSet(0)` — atomic swap to zero |
| `POST` | `/api/concurrency/counter/stress-test?threads=10&incrementsPerThread=1000` | 10 threads × 1000 increments — always exactly 10000 |

```bash
# Increment
curl -X POST http://localhost:8080/api/concurrency/counter/increment

# Stress test — proves correctness under concurrency
curl -X POST "http://localhost:8080/api/concurrency/counter/stress-test?threads=20&incrementsPerThread=500"
```

#### 2. AtomicReference — lock-free object swap

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/active-user` | `get()` — read current reference |
| `POST` | `/api/concurrency/active-user/swap?username=Alice` | `getAndSet()` — unconditional swap |
| `POST` | `/api/concurrency/active-user/cas?expected=Alice&newUser=Bob` | `compareAndSet()` — swap only if expected matches |
| `GET` | `/api/concurrency/active-user/history` | All swaps logged this session |

```bash
curl -X POST "http://localhost:8080/api/concurrency/active-user/swap?username=Alice"
curl -X POST "http://localhost:8080/api/concurrency/active-user/cas?expected=Alice&newUser=Bob"
```

#### 3. CAS — Compare-And-Swap seat reservation

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/seat/status` | All 6 seats — available or reserved |
| `POST` | `/api/concurrency/seat/reserve/{seatId}?passenger=Alice` | `compareAndSet(0,1)` — exactly one caller wins |
| `POST` | `/api/concurrency/seat/reset` | Reset all seats to available |

```bash
# Both calls race for seat 3 — only the first succeeds
curl -X POST "http://localhost:8080/api/concurrency/seat/reserve/3?passenger=Alice"
curl -X POST "http://localhost:8080/api/concurrency/seat/reserve/3?passenger=Bob"
curl http://localhost:8080/api/concurrency/seat/status
```

#### 4. ReentrantLock — bank account transfer

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/account/balances` | Alice, Bob, Carol — each starts at $1000 |
| `POST` | `/api/concurrency/account/transfer?from=Alice&to=Bob&amount=100` | `lock()` — blocks until both account locks acquired |
| `POST` | `/api/concurrency/account/try-transfer?from=Alice&to=Bob&amount=50` | `tryLock()` — returns immediately if account is busy |

```bash
curl -X POST "http://localhost:8080/api/concurrency/account/transfer?from=Alice&to=Bob&amount=100"
curl -X POST "http://localhost:8080/api/concurrency/account/try-transfer?from=Bob&to=Carol&amount=50"
curl http://localhost:8080/api/concurrency/account/balances
```

#### 5. ReadWriteLock — leaderboard

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/leaderboard` | `readLock()` — multiple threads can read simultaneously |
| `POST` | `/api/concurrency/leaderboard/score?player=Alice&delta=50` | `writeLock()` — exclusive, blocks all readers |

```bash
curl http://localhost:8080/api/concurrency/leaderboard
curl -X POST "http://localhost:8080/api/concurrency/leaderboard/score?player=Alice&delta=50"
```

#### 6. StampedLock — optimistic locking (inventory)

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/inventory` | View all stock levels |
| `GET` | `/api/concurrency/inventory/{item}` | `tryOptimisticRead()` → `validate()` → fallback |
| `POST` | `/api/concurrency/inventory/update?item=apples&delta=-10` | Write stamp — invalidates in-flight optimistic reads |

Items: `apples`, `bananas`, `oranges`

```bash
curl http://localhost:8080/api/concurrency/inventory/apples
curl -X POST "http://localhost:8080/api/concurrency/inventory/update?item=apples&delta=-10"
```

#### 7. ConcurrentHashMap — session store

| Method | Path | What it shows |
|---|---|---|
| `POST` | `/api/concurrency/session/login?userId=user-42` | `putIfAbsent()` — atomic, no duplicate sessions |
| `DELETE` | `/api/concurrency/session/logout/{userId}` | `remove()` — atomic removal |
| `POST` | `/api/concurrency/session/pageview?page=/home` | `computeIfAbsent()` + `AtomicInteger` — nested atomics |
| `GET` | `/api/concurrency/session/active` | All sessions and page view counts |

```bash
curl -X POST "http://localhost:8080/api/concurrency/session/login?userId=user-42"
curl -X POST "http://localhost:8080/api/concurrency/session/pageview?page=/home"
curl http://localhost:8080/api/concurrency/session/active
```

#### 8. Semaphore — DB connection pool

| Method | Path | What it shows |
|---|---|---|
| `GET` | `/api/concurrency/database/pool-status` | Available permits / in-use / queued threads |
| `POST` | `/api/concurrency/database/query?sql=SELECT...` | `tryAcquire(2s)` — rejects if all 3 slots busy |
| `POST` | `/api/concurrency/database/query-blocking?sql=SELECT...` | `acquire()` — fair blocking queue |

```bash
# Send 4 at once in separate terminals to see one REJECTED
curl -X POST "http://localhost:8080/api/concurrency/database/query?sql=SELECT+*+FROM+users"
curl http://localhost:8080/api/concurrency/database/pool-status
```

---

## Threading Architecture

### Thread Pool (`AsyncConfig.java`)

```
Incoming HTTP request
        │
        ▼
BulkUserController           (HTTP thread — Tomcat NIO)
        │
        │  for each item: asyncUserService.createUserAsync(user)
        ▼
┌─────────────────────────────────────────┐
│       ThreadPoolTaskExecutor            │
│  core=4  max=10  queue=50               │
│  prefix="user-async-"                   │
│                                         │
│  user-async-1 ── createUser(A)          │
│  user-async-2 ── createUser(B)          │
│  user-async-3 ── deleteUser(3)          │
│  user-async-4 ── getUser(7)             │
└─────────────────────────────────────────┘
        │
        │  CompletableFuture.allOf(futures).join()
        ▼
BulkOperationResult  ←  collected and returned
```

| Setting | Value | Meaning |
|---|---|---|
| `corePoolSize` | 4 | Always-alive threads |
| `maxPoolSize` | 10 | Max threads under burst load |
| `queueCapacity` | 50 | Tasks buffered before new threads spin up |
| `waitForTasksToCompleteOnShutdown` | true | Graceful shutdown — drains queue |
| `awaitTerminationSeconds` | 30 | Max wait time during shutdown |

### Concurrency Primitives Summary

| Primitive | Blocking? | Use Case in this Project |
|---|---|---|
| `AtomicInteger` | No — lock-free CAS | Visitor counter, query ID generator |
| `AtomicReference` | No — lock-free CAS | Active user reference swap |
| `compareAndSet` | No — single CPU instruction | Seat reservation (one winner guaranteed) |
| `ConcurrentHashMap` | Minimal — per-bucket | Session store, page-view counters |
| `StampedLock` (optimistic) | No (happy path) | Inventory reads — zero overhead when no write |
| `ReentrantReadWriteLock` | Readers share; writer exclusive | Leaderboard scores |
| `ReentrantLock` | Yes — blocks caller | Bank transfer — ordered locking prevents deadlock |
| `Semaphore` | Yes (or tryAcquire) | DB connection pool capped at 3 |

---

## Docker Architecture

### Multi-Stage Build

```
Stage 1: maven:3.9-eclipse-temurin-17          (~500 MB image)
  ├── COPY pom.xml
  ├── RUN mvn dependency:go-offline             ← cached layer
  ├── COPY src/
  └── RUN mvn package -DskipTests              → target/*.jar

Stage 2: eclipse-temurin:17-jre-jammy          (~180 MB image)
  ├── adduser spring (non-root)
  ├── COPY --from=Stage1  target/*.jar  app.jar
  └── ENTRYPOINT ["java", "-jar", "app.jar"]

Final image size: ~210 MB  (no Maven, no JDK, no source code)
```

### docker-compose.yml settings

| Key | Value | Meaning |
|---|---|---|
| `build: .` | current dir | Builds from local Dockerfile |
| `ports: 8080:8080` | host:container | Maps localhost:8080 into the container |
| `restart: unless-stopped` | auto-restart | Recovers from JVM crashes |
| `healthcheck` | `/api-docs` every 30s | Marks container unhealthy after 3 failures |
| `start_period: 40s` | grace period | JVM warmup before health checks count |

### Key Docker commands

```bash
# Build image without starting
docker compose build

# Force full rebuild (no cache)
docker compose build --no-cache

# Start detached, tail logs
docker compose up -d --build
docker logs -f springboot-rest-api

# Shell into the running container
docker exec -it springboot-rest-api sh

# Stop + remove container (image kept)
docker compose down

# Stop + remove container AND image
docker compose down --rmi all
```

---

## Interactive Docs

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | Swagger UI — browse and test every endpoint |
| http://localhost:8080/api-docs | OpenAPI 3 JSON spec |
| http://localhost:8080/h2-console | H2 in-browser SQL console |

**H2 Console login:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: *(leave empty)*

**Learning guides (open in browser):**
- `docker-guide.html` — Docker integration walkthrough with diagrams
- `concurrency-guide.html` — Concurrency deep-dive with SVG diagrams per primitive

---

## Testing

### Swagger UI (easiest)

1. Open `http://localhost:8080/swagger-ui.html`
2. Pick any endpoint, click **Try it out**, fill parameters, click **Execute**
3. Read the `explanation` field in Concurrency demo responses — it names the exact Java API called

### Suggested test flows

**Prove AtomicInteger correctness:**
```bash
# Reset then stress test — result.actual should always equal result.expected
curl -X POST http://localhost:8080/api/concurrency/counter/reset
curl -X POST "http://localhost:8080/api/concurrency/counter/stress-test?threads=20&incrementsPerThread=1000"
```

**Race two passengers for the same seat:**
```bash
curl -X POST http://localhost:8080/api/concurrency/seat/reset
# Run both in parallel — exactly one gets RESERVED, one gets ALREADY_TAKEN
curl -X POST "http://localhost:8080/api/concurrency/seat/reserve/1?passenger=Alice" &
curl -X POST "http://localhost:8080/api/concurrency/seat/reserve/1?passenger=Bob" &
wait
curl http://localhost:8080/api/concurrency/seat/status
```

**Exhaust the Semaphore pool:**
```bash
# Fire 4 concurrent queries — pool holds 3, fourth gets REJECTED
for i in 1 2 3 4; do
  curl -X POST "http://localhost:8080/api/concurrency/database/query?sql=SELECT+$i" &
done
wait
```

**ReadWriteLock — concurrent leaderboard reads:**
```bash
# Fire 5 reads simultaneously — all succeed because they share the ReadLock
for i in 1 2 3 4 5; do
  curl http://localhost:8080/api/concurrency/leaderboard &
done
wait
```

**Bank transfer loop:**
```bash
curl http://localhost:8080/api/concurrency/account/balances
curl -X POST "http://localhost:8080/api/concurrency/account/transfer?from=Alice&to=Bob&amount=200"
curl -X POST "http://localhost:8080/api/concurrency/account/transfer?from=Bob&to=Carol&amount=100"
curl http://localhost:8080/api/concurrency/account/balances
```

### Maven tests

```bash
# Run unit tests
mvn test

# Build + test
mvn clean verify
```

---

## Troubleshooting

**Port 8080 already in use:**
```yaml
# docker-compose.yml
ports:
  - "9090:8080"   # map host 9090 → container 8080
```
Or locally: `server.port=9090` in `application.properties`.

**Docker build fails — Java version mismatch:**  
The Dockerfile pins `eclipse-temurin:17`. If your local Maven uses a different JDK, the Docker build is unaffected (it uses its own JDK inside the container).

**H2 data gone after restart:**  
Expected — H2 is in-memory. `DataInitializer` re-seeds the 4 sample users every startup.

**Semaphore endpoint times out:**  
`/database/query` holds a slot for 600 ms (simulated query). Sending more than 3 simultaneously means some wait up to 2 s then return `REJECTED`. Use `/database/query-blocking` to queue instead of reject.

**Container marked unhealthy:**  
The health check polls `/api-docs` every 30 s. If Spring Boot hasn't finished starting within 40 s (`start_period`), check logs: `docker logs springboot-rest-api`.

---

## Sample Data

Four users are seeded by `DataInitializer` on every startup:

| ID | Name | Email |
|---|---|---|
| 1 | John Doe | john.doe@example.com |
| 2 | Jane Smith | jane.smith@example.com |
| 3 | Bob Johnson | bob.johnson@example.com |
| 4 | Alice Williams | alice.williams@example.com |

---

## License

MIT License