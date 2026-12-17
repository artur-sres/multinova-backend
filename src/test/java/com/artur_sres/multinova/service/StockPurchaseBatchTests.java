package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.*;
import com.artur_sres.multinova.domain.enums.StockEntryType;
import com.artur_sres.multinova.dto.stock_purchase.StockPurchaseRequestDTO;
import com.artur_sres.multinova.dto.stock_purchase_item.StockPurchaseItemRequestDTO;
import com.artur_sres.multinova.mapper.StockPurchaseMapper;
import com.artur_sres.multinova.repository.*;
import com.artur_sres.multinova.security.AuthenticatedUserProvider;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockPurchaseBatchTests {
    @Test void onePurchaseUpdatesBothProductsAndCreatesInstallmentsForTheTotal() {
        var purchases = mock(StockPurchaseRepository.class);
        var products = mock(ProductRepository.class);
        var bills = mock(BillRepository.class);
        var auth = mock(AuthenticatedUserProvider.class);
        var mapper = mock(StockPurchaseMapper.class);
        var user = new User(); user.setId(1L);
        var first = new Product(); first.setName("Caderno"); first.setStock(5);
        var second = new Product(); second.setName("Caneta"); second.setStock(2);
        when(auth.getCurrentUser()).thenReturn(user);
        when(products.findByIdAndUserIdAndDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(first));
        when(products.findByIdAndUserIdAndDeletedAtIsNull(2L, 1L)).thenReturn(Optional.of(second));
        when(purchases.save(any())).thenAnswer(call -> { StockPurchase purchase = call.getArgument(0); purchase.setId(15L); return purchase; });
        var dto = new StockPurchaseRequestDTO(); dto.setEntryType(StockEntryType.PENDING); dto.setDueDate(LocalDate.of(2025, 1, 31)); dto.setInstallments(3);
        dto.setItems(List.of(item(1L, 3, "10.01"), item(2L, 2, "2.50")));
        new StockPurchaseService(purchases, products, auth, mapper, bills).create(dto);
        assertEquals(8, first.getStock()); assertEquals(4, second.getStock());
        var saved = ArgumentCaptor.forClass(StockPurchase.class); verify(purchases).save(saved.capture());
        assertEquals(new BigDecimal("35.03"), saved.getValue().getTotalAmount());
        assertEquals(2, saved.getValue().getItems().size());
        var installments = ArgumentCaptor.forClass(Bill.class); verify(bills, times(3)).save(installments.capture());
        assertEquals(List.of(new BigDecimal("11.68"), new BigDecimal("11.68"), new BigDecimal("11.67")), installments.getAllValues().stream().map(Bill::getAmount).toList());
        assertEquals(List.of(LocalDate.of(2025, 1, 31), LocalDate.of(2025, 2, 28), LocalDate.of(2025, 3, 31)), installments.getAllValues().stream().map(Bill::getDueDate).toList());
    }

    @Test void rejectsInvalidCostsAndStockOverflow() {
        var purchases = mock(StockPurchaseRepository.class); var products = mock(ProductRepository.class);
        var auth = mock(AuthenticatedUserProvider.class); var user = new User(); user.setId(1L);
        when(auth.getCurrentUser()).thenReturn(user);
        var product = new Product(); product.setName("Produto"); product.setStock(Integer.MAX_VALUE);
        when(products.findByIdAndUserIdAndDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(product));
        var service = new StockPurchaseService(purchases, products, auth, mock(StockPurchaseMapper.class), mock(BillRepository.class));
        var dto = new StockPurchaseRequestDTO(); dto.setEntryType(StockEntryType.PAID);
        dto.setItems(List.of(item(1L, 1, "1.001"))); assertThrows(ResponseStatusException.class, () -> service.create(dto));
        dto.setItems(List.of(item(1L, 1, "1.00"))); assertThrows(ResponseStatusException.class, () -> service.create(dto));
        verify(purchases, never()).save(any());
    }

    private static StockPurchaseItemRequestDTO item(long id, int quantity, String cost) {
        var item = new StockPurchaseItemRequestDTO(); item.setProductId(id); item.setQuantity(quantity); item.setUnitCost(new BigDecimal(cost)); return item;
    }
}
