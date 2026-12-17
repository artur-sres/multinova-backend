package com.artur_sres.multinova.controller;

import com.artur_sres.multinova.domain.enums.SaleStatus;
import com.artur_sres.multinova.domain.enums.BillStatus;
import com.artur_sres.multinova.service.PagedListService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/pages")
public class PagedListController {
    private final PagedListService service;
    public PagedListController(PagedListService service) { this.service = service; }
    @GetMapping("/products")
    public Object products(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "") String search, @RequestParam(required = false) Long brandId, @RequestParam(required = false) Long categoryId, @RequestParam(required = false) BigDecimal min, @RequestParam(required = false) BigDecimal max) { return service.products(page, search, brandId, categoryId, min, max); }
    @GetMapping("/customers")
    public Object customers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "") String search) { return service.customers(page, search); }
    @GetMapping("/sales")
    public Object sales(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) SaleStatus status, @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to) { return service.sales(page, status, from, to); }
    @GetMapping("/bills")
    public Object bills(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) BillStatus status, @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to) { return service.bills(page, status, from, to); }
}
