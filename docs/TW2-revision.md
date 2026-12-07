# TW2 revision following technical review

Base: the three Java projects in the team's E10(2).zip. The historical TW1 source and the TW3 client have not been changed. Original Gradle and dependency versions retained.

## Code decisions

- All application-owned gateway and DAO interfaces now use the `I` prefix. `JpaRepository`, `Runnable`, `OncePerRequestFilter` and `CommandLineRunner` remain valid Java infrastructure; omit framework/library types from the design UML, not the implementation.
- `PlantGatewayFactory.createPlant(String plantId): IPlantGateway` constructs the appropriate gateway. Only the factory selects HTTP versus TCP. AppServices hold/use the interface, never the concrete classes. Addresses and timeouts are read from properties.
- `PlantAppService.getCapacity(String, LocalDate): PlantCapacity` validates the plant catalog and obtains capacity via the factory and gateway. The old TW1 local capacity map, `reserveCapacity()`, compatibility constructors and `assignDumpstersLegacy()` were removed. The central `Plant` has only id and name. The HTTP client is opened and closed per remote request; the old stored `httpClient` attribute is no longer present in `PlasSbGateway`. The old transient readings map on `Dumpster` was also removed; `IDumpsterReadingRepository` is the authoritative store.
- `GET /plants` and `GET /dumpsters` added to the existing façade and service layers. `IPlantRepository.findAll()` and `IDumpsterRepository.findAll()` return local catalogs; `PlantDTO` and `DumpsterDTO` are the response types. All DTO class names remain nouns.
- Demo initialization moved to `config/EcoembesDataInitializer`, `config/PlasSbDataInitializer` and `config/ContSocketDataInitializer`. Existing balances are never overwritten by the initializer. PlasSB refreshes the 10-day horizon daily; ContSocket refreshes every minute while running. The ContSocket port and timeout are configurable.
- Existing login/logout, reading, status, history, assignment and retry APIs are retained. The demo timestamp token remains; active-token collisions are avoided. Pending assignment and remote idempotency behavior are retained. HTTP/TCP payload formats are unchanged.
- Tests were updated for the renamed interfaces and methods. Added catalog and pending-recovery checks and a JDK-only ContSocket service smoke test.

## Diagram changes to apply in Visual Paradigm

1. Rename the gateway interface and all 8 repository interfaces with `I`. Keep the realization from concrete gateways to `IPlantGateway`. Remove the framework types and their arrows (not the application-specific classes).
2. `PlantGatewayFactory` has creation dependencies to both concrete gateways and a dependency on `IPlantGateway` (return type). Rename `forPlant` to `createPlant`. `PlantAppService` has an association to `IPlantRepository` and the factory, plus a usage dependency on `IPlantGateway` and `PlantCapacity`. `AssignmentAppService` also uses the factory/interface.
3. Remove old methods and fields from `Plant`, `Dumpster`, `PlantAppService` and `AssignmentAppService` as listed above. Add `PlantDTO`; add `getAllPlants()` / `getAllDumpsters()` to both façade and AppService, and `findAll()` to the respective DAO interfaces.
4. Move PlasSB initializer to config; add the central and ContSocket initializers. Show central initializer dependencies to `IEmployeeRepository`, `IPlantRepository`, `Employee` and `Plant`; PlasSB initializer to `IPlantCapacityRepository` and `PlantCapacityDay`; ContSocket initializer to `ContSocketPlantService`. `ContSocketTcpServer` now has `timeoutMs: int` and constructor `(port: int, timeoutMs: int, plantService: ContSocketPlantService)`.
5. See `Check-Recycling-Plant-Capacity.puml`: start the internal flow at PlantController, no H2/database lifelines, no external server implementation classes, alt only for gateway construction, common gateway call outside the alt. The actor is kept as a minimal entry per written statement (p. 9); remove the actor line and use a found message into the controller if the teacher specifically wants it omitted. Gateway internal HTTP/TCP implementation is abstracted behind the interface in this sequence. The attached .puml is a source sketch to transfer into Visual Paradigm, not an updated .vpp file.

The review note "Services.java" does not specify a responsibility or signature. This revision keeps the existing AppService classes and does not invent an additional generic Services class. If the teacher meant a particular class from the sample case, obtain that example before adding it. The PDF requires the actor-to-external-service interaction; the simplified sequence follows the oral note to omit internal classes of the external servers. Confirm that boundary with the teacher if needed.

## Validation and delivery

See `VALIDATION.md` for checks actually run. Run all three Gradle builds in your own environment, then repeat the central API tests and collect fresh screenshots. Do not present the old TW2 evidence as validation of this changed revision. Existing H2 files are not included; old `plant_capacities` tables may remain if reusing the old H2 database with ddl-auto=update, but are no longer mapped or used. Keep the old database and use fresh data for the revised demonstration.
