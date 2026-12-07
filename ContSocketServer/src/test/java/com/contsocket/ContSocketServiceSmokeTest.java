package com.contsocket;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;

import com.contsocket.config.ContSocketDataInitializer;
import com.contsocket.model.AssignmentNotice;
import com.contsocket.service.ContSocketPlantService;

public class ContSocketServiceSmokeTest {
    public static void main(String[] args) {
        ContSocketPlantService service = new ContSocketPlantService();
        ContSocketDataInitializer initializer = new ContSocketDataInitializer(service, new BigDecimal("30"));
        LocalDate date = LocalDate.now();
        initializer.refresh();
        equal("30", service.checkCapacity(date).availableCapacityTons());
        equal("30", service.checkCapacity(date.plusDays(10)).availableCapacityTons());
        expect(NoSuchElementException.class, () -> service.checkCapacity(date.plusDays(11)));
        AssignmentNotice notice = new AssignmentNotice("AS-TEST", date, 1, 60, new BigDecimal("0.003"));
        if (!service.registerAssignment(notice).accepted()) throw new AssertionError("Rejected valid notice");
        equal("29.997", service.checkCapacity(date).availableCapacityTons());
        service.registerAssignment(notice);
        initializer.refresh();
        equal("29.997", service.checkCapacity(date).availableCapacityTons());
        expect(IllegalStateException.class, () -> service.registerAssignment(
                new AssignmentNotice("AS-TEST", date, 1, 80, new BigDecimal("0.004"))));
        expect(IllegalStateException.class, () -> service.registerAssignment(
                new AssignmentNotice("AS-TOO-LARGE", date, 1, 700000, new BigDecimal("35"))));
        equal("29.997", service.checkCapacity(date).availableCapacityTons());
        System.out.println("ContSocket service smoke test: PASS");
    }

    private static void equal(String expected, BigDecimal actual) {
        if (new BigDecimal(expected).compareTo(actual) != 0) throw new AssertionError(expected + " != " + actual);
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) return;
            throw e;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
