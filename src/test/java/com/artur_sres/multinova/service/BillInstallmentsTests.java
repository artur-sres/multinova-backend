package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class BillInstallmentsTests {
    @Test void splitsCentsAndReturnsToOriginalDayAfterShortMonth() {
        var bills = BillInstallments.create(new User(), "Conta", null, new BigDecimal("10.00"), LocalDate.of(2025, 1, 31), 3);
        assertEquals(new BigDecimal("3.34"), bills.get(0).getAmount());
        assertEquals(new BigDecimal("3.33"), bills.get(1).getAmount());
        assertEquals(new BigDecimal("3.33"), bills.get(2).getAmount());
        assertEquals(LocalDate.of(2025, 2, 28), bills.get(1).getDueDate());
        assertEquals(LocalDate.of(2025, 3, 31), bills.get(2).getDueDate());
    }
    @Test void rejectsZeroValueInstallments() {
        assertThrows(ResponseStatusException.class, () -> BillInstallments.create(new User(), "Conta", null, new BigDecimal("0.02"), LocalDate.now(), 3));
    }
}
