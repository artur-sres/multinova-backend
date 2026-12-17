package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.User;
import com.artur_sres.multinova.domain.Sale;
import com.artur_sres.multinova.domain.enums.BillStatus;
import com.artur_sres.multinova.domain.enums.SaleStatus;
import com.artur_sres.multinova.dto.product.ProductResponseDTO;
import com.artur_sres.multinova.dto.customer.CustomerResponseDTO;
import com.artur_sres.multinova.dto.bill.BillResponseDTO;
import com.artur_sres.multinova.dto.sale.SaleResponseDTO;
import com.artur_sres.multinova.mapper.SaleMapper;
import com.artur_sres.multinova.repository.SaleRepository;
import com.artur_sres.multinova.security.AuthenticatedUserProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@SpringBootTest
@Transactional
class PagedListIntegrationTests {
    @Autowired JdbcTemplate jdbc;
    @Test void filtersBeforePaginationAndKeepsAccountsIsolated() {
        String suffix = UUID.randomUUID().toString();
        long userId = jdbc.queryForObject("INSERT INTO users(name,email,password,is_verified) VALUES ('Teste',?,'hash',true) RETURNING id", Long.class, suffix + "@example.invalid");
        long otherId = jdbc.queryForObject("INSERT INTO users(name,email,password,is_verified) VALUES ('Outro',?,'hash',true) RETURNING id", Long.class, "other-" + suffix + "@example.invalid");
        for (int i = 0; i < 23; i++) {
            long id = jdbc.queryForObject("INSERT INTO products(user_id,name,stock) VALUES (?, ?, 0) RETURNING id", Long.class, userId, "Café " + i);
            jdbc.update("INSERT INTO prices(product_id,purchase_price,sale_price) VALUES (?, 1, ?)", id, i < 21 ? 10 : 30);
            jdbc.update("INSERT INTO customers(user_id,name,debt_balance) VALUES (?, ?, 0)", userId, "José " + i);
        }
        jdbc.update("INSERT INTO customers(user_id,name,debt_balance) VALUES (?, 'José privado', 0)", otherId);
        long customerId = jdbc.queryForObject("SELECT id FROM customers WHERE user_id = ? ORDER BY id LIMIT 1", Long.class, userId);
        jdbc.update("INSERT INTO sales(user_id,customer_id,total_amount,sale_date,status) VALUES (?, ?, 10, '2026-12-20 12:00', 'COMPLETED'), (?, ?, 10, '2027-01-20 12:00', 'CANCELLED')", userId, customerId, userId, customerId);
        jdbc.update("INSERT INTO bills(user_id,name,amount,due_date,status) VALUES (?, 'Conta', 10, '2026-12-20', 'PENDING'), (?, 'Outra', 10, '2027-01-20', 'PAID'), (?, 'Privada', 10, '2026-12-20', 'PENDING')", userId, userId, otherId);
        var auth = mock(AuthenticatedUserProvider.class); var user = new User(); user.setId(userId); when(auth.getCurrentUser()).thenReturn(user);
        var products = mock(ProductService.class); when(products.searchById(anyLong())).thenAnswer(call -> { var dto = new ProductResponseDTO(); dto.setId(call.getArgument(0)); return dto; });
        var customers = mock(CustomerService.class); when(customers.searchById(anyLong())).thenAnswer(call -> { var dto = new CustomerResponseDTO(); dto.setId(call.getArgument(0)); return dto; });
        var bills = mock(BillService.class); when(bills.searchById(anyLong())).thenAnswer(call -> { var dto = new BillResponseDTO(); dto.setId(call.getArgument(0)); return dto; });
        var sales = mock(SaleRepository.class); var sale = new Sale(); sale.setUser(user); when(sales.findById(anyLong())).thenReturn(Optional.of(sale));
        var saleMapper = mock(SaleMapper.class); when(saleMapper.toResponseDTO(sale)).thenReturn(new SaleResponseDTO());
        var service = new PagedListService(jdbc, auth, products, customers, bills, sales, saleMapper);
        var first = service.products(0, "cafe", null, null, null, new BigDecimal("10"));
        var second = service.products(1, "cafe", null, null, null, new BigDecimal("10"));
        assertEquals(20, first.items().size()); assertTrue(first.hasMore()); assertEquals(1, second.items().size()); assertFalse(second.hasMore());
        assertEquals(20, service.customers(0, "jose").items().size());
        assertEquals(3, service.customers(1, "jose").items().size());
        assertEquals(1, service.bills(0, BillStatus.PENDING, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).items().size());
        assertEquals(1, service.sales(0, SaleStatus.COMPLETED, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).items().size());
        assertEquals(0, service.sales(0, SaleStatus.CANCELLED, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).items().size());
    }
}
