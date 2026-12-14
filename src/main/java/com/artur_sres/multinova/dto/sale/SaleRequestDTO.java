package com.artur_sres.multinova.dto.sale;

import com.artur_sres.multinova.dto.sale_item.SaleItemRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SaleRequestDTO {
    @jakarta.validation.constraints.DecimalMin("0.00")
    @jakarta.validation.constraints.Digits(integer = 8, fraction = 2)
    private java.math.BigDecimal initialPayment = java.math.BigDecimal.ZERO;
    public java.math.BigDecimal getInitialPayment() { return initialPayment; }
    public void setInitialPayment(java.math.BigDecimal value) { this.initialPayment = value; }

    @NotNull(message = "Customer is required.")
    private Long customerId;

    @NotEmpty(message = "A sale must have at least one item.")
    @Valid
    private List<SaleItemRequestDTO> items;

    public Long getCustomerId() {return customerId;}
    public void setCustomerId(Long customerId) {this.customerId = customerId;}

    public List<SaleItemRequestDTO> getItems() {return items;}
    public void setItems(List<SaleItemRequestDTO> items) {this.items = items;}
}
