# Central REST API — revised TW2

Base URL `http://localhost:8080`. Dates use ISO `YYYY-MM-DD`; JSON bodies use `Content-Type: application/json`. Login is public; all other operations require Bearer authentication. Successful list operations return arrays (possibly empty).

| HTTP | Path | Input | Successful output |
|---|---|---|---|
| POST | `/login` | `LoginRequestDTO`: email, password (String) | 200 `LoginResponseDTO`: token (String) |
| POST | `/logout` | Bearer token | 204, no body |
| GET | `/plants` | Bearer token | 200 `List<PlantDTO>`: id, name (String) |
| GET | `/dumpsters` | Bearer token | 200 `List<DumpsterDTO>` |
| POST | `/dumpsters` | `DumpsterRequestDTO`: id, address, postalCode (String); initialCapacity (Integer) | 201 `DumpsterDTO` (same fields) |
| PUT | `/dumpsters/{id}` | id (String); `DumpsterReadingRequestDTO`: date (LocalDate), estimatedContainers (Integer), fillLevel (FillLevel) | 200 `DumpsterReadingResponseDTO`: id, date, estimatedContainers, fillLevel |
| GET | `/dumpsters/{id}/usage` | id; startDate, endDate (LocalDate) | 200 `DumpsterUsageDTO`: dumpsterId, startDate, endDate, readings (`List<DumpsterReadingDTO>`) |
| GET | `/dumpsters/status` | postalCode (String); date (LocalDate) | 200 `DumpsterStatusDTO`: postalCode, date, dumpsters (`List<DumpsterInfoDTO>`) |
| GET | `/plants/{id}/capacity` | id (String); date (LocalDate) | 200 `PlantCapacityDTO`: plantId (String), date (LocalDate), availableCapacityTons (Double) |
| POST | `/assignments` | `AssignmentRequestDTO`: plantId (String), date (LocalDate), dumpsterIds (`List<String>`) | 201 `AssignmentDTO`: assignmentId, plantId, date, dumpsterIds, totalDumpsters, totalPackagingContainers, employeeId |
| POST | `/assignments/{id}/confirm` | id (String) | 204, no body |

`FillLevel` is GREEN, ORANGE or RED. The two catalog endpoints do not call the remote servers. `/dumpsters/status` returns readings for a given postcode and date. `/plants/{id}/capacity` uses the real remote plant; no locally cached capacity is used.

Common errors: 400 invalid input, 401 missing/invalid token, 404 unknown resource or date, 409 duplicate/conflict/insufficient capacity, 503 remote plant unavailable. A failed remote transport retains the PENDING assignment ID for retry. A confirmed assignment cannot be confirmed again.

## Minimal verification order

1. Start all servers. Login and set the Bearer token. GET `/plants` should list PL-01 and PL-02; GET `/dumpsters` should initially return `[]` for a fresh database.
2. POST `/dumpsters` with `{"id":"D-201","address":"Test 1","postalCode":"48200","initialCapacity":100}`; repeat for D-202. GET `/dumpsters` should list both. Duplicate creation should return 409.
3. PUT readings for today's date (75 ORANGE and 30 GREEN); repeat a reading with a new count to verify replacement, then set it back to 75. Verify `/usage` and `/status`.
4. Check both plant capacities; initial balances 25.5 and 30 tonnes. Assign D-201 and D-202 to PL-01; capacity becomes 25.49475. Create another dumpster and a reading of 60; assign it to PL-02; capacity becomes 29.997.
5. Check unknown plant/date, insufficient capacity, duplicate assignment and a stopped plant. Check pending recovery by restarting the plant and confirming the stored ID. Note that ContSocket loses state on restart by design.
6. Restart central and PlasSB, login again, verify catalogs, readings, assignments and PlasSB balance. Logout, then reuse the token: 401.
