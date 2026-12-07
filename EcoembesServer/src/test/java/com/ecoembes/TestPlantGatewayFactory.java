package com.ecoembes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ecoembes.domain.AssignmentNotice;
import com.ecoembes.domain.AssignmentReceipt;
import com.ecoembes.domain.PlantCapacity;
import com.ecoembes.external.IPlantGateway;
import com.ecoembes.external.PlantGatewayFactory;

/** Deterministic test double for the remote plant APIs; no network required. */
final class TestPlantGatewayFactory extends PlantGatewayFactory {
    private final Map<String, IPlantGateway> gateways = new HashMap<>();
    private boolean available = true;

    void setAvailable(boolean available) {
        this.available = available;
    }

    TestPlantGatewayFactory() {
        super("http://localhost:8082", "localhost", 8081, 3000);
        gateways.put("PL-01", gateway("25.50000"));
        gateways.put("PL-02", gateway("30.00000"));
    }

    @Override
    public IPlantGateway createPlant(String plantId) {
        if (!available) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        IPlantGateway gateway = gateways.get(plantId);
        if (gateway == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return gateway;
    }

    private IPlantGateway gateway(String initial) {
        Map<LocalDate, BigDecimal> capacities = new HashMap<>();
        Map<String, AssignmentNotice> accepted = new HashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 0; i <= 10; i++) capacities.put(today.plusDays(i), new BigDecimal(initial));
        return new IPlantGateway() {
            @Override
            public PlantCapacity checkCapacity(LocalDate date) {
                BigDecimal balance = capacities.get(date);
                if (balance == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                return new PlantCapacity(date, balance);
            }
            @Override
            public AssignmentReceipt registerAssignment(AssignmentNotice notice) {
                AssignmentNotice previous = accepted.get(notice.assignmentId());
                if (previous != null) {
                    if (!previous.equals(notice)) throw new ResponseStatusException(HttpStatus.CONFLICT);
                    return new AssignmentReceipt(notice.assignmentId(), true);
                }
                BigDecimal balance = checkCapacity(notice.date()).availableCapacityTons();
                if (balance.compareTo(notice.requiredTons()) < 0) throw new ResponseStatusException(HttpStatus.CONFLICT);
                capacities.put(notice.date(), balance.subtract(notice.requiredTons()));
                accepted.put(notice.assignmentId(), notice);
                return new AssignmentReceipt(notice.assignmentId(), true);
            }
        };
    }
}
