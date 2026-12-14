package com.artur_sres.multinova.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class HistoryVisualFilterTests {
    @Test void combinesOnlyWhitelistedCategories() {
        String filter = HistoryService.visualFilter("visual:income,stock");
        assertTrue(filter.contains("'CUSTOMER_PAYMENT'"));
        assertTrue(filter.contains("'SALE_CREATED'"));
        assertTrue(filter.contains(" OR "));
        assertFalse(filter.contains("'BILL_CREATED'"));
        assertThrows(ResponseStatusException.class, () -> HistoryService.visualFilter("visual:income,invalid"));
    }
}
