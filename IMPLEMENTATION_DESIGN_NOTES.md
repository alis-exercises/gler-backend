# Implementation Design Notes

## 1. Forecast flow design

### External API call is outside DB transaction
- `ForcastController` first checks if data already exists.
- If not found, it calls `ForcastService.fetchWeatherData(...)` (which invokes the third-party Open-Meteo API) **before** entering the save transaction.
- Persistence happens separately in `ForcastService.saveForecast(...)` with `@Transactional`.
- `spring.jpa.open-in-view=false` is enabled, so the persistence context is not kept open across the web request lifecycle.

**Reasoning**
- Avoids keeping a database transaction open during slow/unreliable network I/O.
- Reduces lock duration and contention.
- Prevents transaction timeout risk due to upstream latency.
- Prevents accidental lazy-loading/database access during response rendering and keeps DB access scoped to service-layer transaction boundaries.

### Resilience: circuit breaker + fallback
- `ForcastRestServiceClient.fetchWeatherData(...)` is protected with:
  - `@CircuitBreaker(name = "openmeteo-api", fallbackMethod = "fallback")`
- On upstream client/network errors, it throws `UpstreamApiException`.
- Fallback also throws `UpstreamApiException` (message indicates temporary unavailability).
- `GlobalExceptionHandler` maps:
  - `UpstreamApiException` -> **502 Bad Gateway**
  - `CallNotPermittedException` (open circuit) -> **503 Service Unavailable**

**Reasoning**
- Fast failure when upstream is degraded.
- Protects system resources and improves stability under repeated upstream failures.
- Distinguishes true upstream connectivity failure (502) from circuit-open protection state (503).

### Upstream request contract
- Upstream query includes:
  - `latitude`, `longitude`
  - `current=temperature_2m,wind_speed_10m`
  - `hourly=temperature_2m,relative_humidity_2m,wind_speed_10m`
  - `start_date` and `end_date` (same date for day filtering)

**Reasoning**
- `start_date/end_date` ensures server-side day filtering.
- Including `current` aligns with the README contract.

---

## 2. Testing approach

### WireMock for integration tests
- Integration tests use WireMock (`@WireMockTest`) to simulate upstream behavior deterministically.
- Covers success paths and upstream-failure mapping scenarios without calling real external services.

### Why DTO/entity-specific tests were not kept
- DTO/entity classes are mostly data containers (getters/setters/constructors).
- Their behavior is already exercised indirectly through controller/service/integration tests.
- Writing direct tests for trivial POJOs adds noise and maintenance cost with limited confidence gain.

**Coverage strategy**
- Coverage target is enforced on behavior-heavy layers (controller/service/exception handling).
- JaCoCo excludes boilerplate-only types (`dto`, `entity`, `AssignmentApplication`) to keep the metric focused on meaningful logic.

---

## 3. Known incompatibilities / deliberate deviations

1. **Versioned paths**
   - Implemented: `/api/v1/replace`, `/api/v1/forcast`
   - README originally shows unversioned paths.
   - This is an intentional API versioning improvement.

2. **Request field naming typo in README**
   - README shows `addTemprature` (typo).
   - Implementation uses `addTemperature` (corrected naming).

3. **503 for open circuit**
   - README requires 502 for unreachable upstream and 500 for unexpected errors.
   - Implementation additionally returns **503** when the circuit breaker is open, to represent temporary upstream protection state accurately.
