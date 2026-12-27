package com.taimoor.library.service;

import com.taimoor.library.config.LibraryProperties;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculationTest {
    private final LoanService service = new LoanService(null, null, null, properties(10), null);

    private static LibraryProperties properties(int finePerDay) {
        LibraryProperties props = new LibraryProperties();
        props.setFinePerDay(finePerDay);
        return props;
    }

    @Test void returnedOnDueDateHasNoFine() {
        assertEquals(0, service.calculateFine(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)));
    }

    @Test void returnedEarlyHasNoFine() {
        assertEquals(0, service.calculateFine(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 18)));
    }

    @Test void oneDayLateCostsOneDayFine() {
        assertEquals(10, service.calculateFine(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21)));
    }

    @Test void fiveDaysLateCostsFiveDaysFine() {
        assertEquals(50, service.calculateFine(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 25)));
    }

    @Test void thirtyDaysLateCostsThirtyDaysFine() {
        assertEquals(300, service.calculateFine(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));
    }

    @Test void fineRateIsConfigurable() {
        LoanService custom = new LoanService(null, null, null, properties(25), null);
        assertEquals(75, custom.calculateFine(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23)));
    }
}
