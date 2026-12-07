package com.ecoembes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.ecoembes.dao.IAssignmentItemRepository;
import com.ecoembes.dao.IEmployeeRepository;
import com.ecoembes.domain.AssignmentStatus;
import org.springframework.transaction.PlatformTransactionManager;
import com.ecoembes.dao.IAssignmentRepository;
import com.ecoembes.dao.IDumpsterReadingRepository;
import com.ecoembes.dao.IDumpsterRepository;
import com.ecoembes.dao.IPlantRepository;
import com.ecoembes.domain.Assignment;
import com.ecoembes.domain.Dumpster;
import com.ecoembes.domain.DumpsterReading;
import com.ecoembes.domain.Employee;
import com.ecoembes.domain.FillLevel;
import com.ecoembes.service.AssignmentAppService;
import com.ecoembes.service.DumpsterAppService;
import com.ecoembes.service.PlantAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:ecoembes_test;DB_CLOSE_DELAY=-1",
		"spring.jpa.hibernate.ddl-auto=create-drop" })
class AssignmentAppServiceTest {

	@Autowired
	private IDumpsterRepository dumpsterRepository;

	@Autowired
	private IDumpsterReadingRepository readingRepository;
	@Autowired
	private IPlantRepository plantRepository;
	@Autowired
	private IAssignmentRepository assignmentRepository;
	@Autowired
	private IAssignmentItemRepository assignmentItemRepository;
	@Autowired
	private IEmployeeRepository employeeRepository;
	@Autowired
	private PlatformTransactionManager transactionManager;
	private Employee employee;
	private DumpsterAppService dumpsterAppService;
	private PlantAppService plantAppService;
	private AssignmentAppService assignmentAppService;
	private LocalDate date;
    private TestPlantGatewayFactory factory;

	@BeforeEach
	void setUp() {

		assignmentItemRepository.deleteAllInBatch();
		assignmentRepository.deleteAllInBatch();
		readingRepository.deleteAll();
		dumpsterRepository.deleteAll();

		dumpsterAppService = new DumpsterAppService(dumpsterRepository, readingRepository);
		factory = new TestPlantGatewayFactory();
		plantAppService = new PlantAppService(plantRepository, factory);
		assignmentAppService = new AssignmentAppService(dumpsterAppService, plantAppService, assignmentRepository, factory, transactionManager);
		employee = employeeRepository.findById("EMP-001").orElseThrow();
		date = LocalDate.now();

		createDumpster("D-101", 75);
		createDumpster("D-102", 30);
	}

	private void createDumpster(String id, int containers) {
		dumpsterAppService.createDumpster(new Dumpster(id, "Calle Mayor 12", "48001", 100));
		dumpsterAppService.updateDumpster(id, new DumpsterReading(date, containers, FillLevel.GREEN));
	}

    @Test
    void testGetAllDumpsters() {
        assertEquals(List.of("D-101", "D-102"),
                dumpsterAppService.getAllDumpsters().stream().map(Dumpster::id).toList());
        assertEquals(2, new com.ecoembes.facade.DumpsterController(dumpsterAppService)
                .getAllDumpsters().getBody().size());
    }

    @Test
    void testPendingAssignmentCanBeRecovered() {
        factory.setAvailable(false);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> assignmentAppService.assignDumpsters("PL-02", date, List.of("D-101"), employee));
        assertEquals(503, error.getStatusCode().value());
        Assignment pending = assignmentRepository.findAll().getFirst();
        assertEquals(AssignmentStatus.PENDING, pending.getStatus());
        factory.setAvailable(true);
        Assignment confirmed = assignmentAppService.confirmAssignment(pending.assignmentId());
        assertEquals(pending.assignmentId(), confirmed.assignmentId());
        assertEquals(AssignmentStatus.CONFIRMED, confirmed.getStatus());
        assertEquals(29.99625, plantAppService.getCapacity("PL-02", date)
                .availableCapacityTons().doubleValue(), 0.000001);
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> assignmentAppService.confirmAssignment(pending.assignmentId())).getStatusCode().value());
    }

	@Test
	void testCreateAssignment() {
		Assignment result = assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101", "D-102"), employee);

		assertEquals("PL-01", result.plant().getId());
		assertEquals(2, result.totalDumpsters());
		assertEquals(105, result.totalPackagingContainers());
		assertEquals("EMP-001", result.employee().getEmployeeId());
        assertEquals(AssignmentStatus.CONFIRMED, result.getStatus());
	}

	@Test
	void testPlantNotFound() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-99", date, List.of("D-101"), employee));
		assertEquals(404, error.getStatusCode().value());
	}

	@Test
	void testDumpsterNotFound() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date, List.of("D-999"), employee));
		assertEquals(404, error.getStatusCode().value());
	}

	@Test
	void testEmployeeNotAuthenticated() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101"), null));
		assertEquals(401, error.getStatusCode().value());
	}

	@Test
	void testRepeatedDumpster() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101", " D-101 "), employee));
		assertEquals(400, error.getStatusCode().value());
	}

	@Test
	void testEmptyDumpsterList() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date, List.of(), employee));
		assertEquals(400, error.getStatusCode().value());
	}

	@Test
	void testReadingNotFound() {
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date.plusDays(1), List.of("D-101"), employee));
		assertEquals(404, error.getStatusCode().value());
	}

	@Test
	void testAssignmentIdsAreUnique() {
		Assignment first = assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101"), employee);
		Assignment second = assignmentAppService.assignDumpsters("PL-01", date, List.of("D-102"), employee);

		assertNotEquals(first.assignmentId(), second.assignmentId());
	}

	@Test
	void testAssignmentReservesCapacity() {
		double capacityBefore = plantAppService.getCapacity("PL-01", date).availableCapacityTons().doubleValue();

		assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101"), employee);

		double capacityAfter = plantAppService.getCapacity("PL-01", date).availableCapacityTons().doubleValue();

		// 75 envases x 0.05 kg / 1000 = 0.00375 toneladas.
		assertEquals(capacityBefore - 0.00375, capacityAfter, 0.000001);
	}

	@Test
	void testInsufficientPlantCapacity() {
		dumpsterAppService.createDumpster(new Dumpster("D-103", "Calle Mayor 12", "48001", 600000));
		dumpsterAppService.updateDumpster("D-103", new DumpsterReading(date, 510001, FillLevel.GREEN));

		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-01", date, List.of("D-103"), employee));

		assertEquals(409, error.getStatusCode().value());
		assertEquals(25.5, plantAppService.getCapacity("PL-01", date).availableCapacityTons().doubleValue(), 0.000001);
	}

	@Test
	void testDumpsterCannotBeAssignedTwice() {
		assignmentAppService.assignDumpsters("PL-01", date, List.of("D-101"), employee);

		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> assignmentAppService.assignDumpsters("PL-02", date, List.of("D-101"), employee));

		assertEquals(409, error.getStatusCode().value());
	}
}
