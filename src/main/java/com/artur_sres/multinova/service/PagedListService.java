package com.artur_sres.multinova.service;

import com.artur_sres.multinova.dto.product.ProductResponseDTO;
import com.artur_sres.multinova.dto.customer.CustomerResponseDTO;
import com.artur_sres.multinova.dto.sale.SaleResponseDTO;
import com.artur_sres.multinova.dto.bill.BillResponseDTO;
import com.artur_sres.multinova.domain.enums.SaleStatus;
import com.artur_sres.multinova.domain.enums.BillStatus;
import com.artur_sres.multinova.mapper.SaleMapper;
import com.artur_sres.multinova.repository.SaleRepository;
import com.artur_sres.multinova.security.AuthenticatedUserProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Service
@Transactional(readOnly = true)
public class PagedListService {
    public record Page<T>(List<T> items, boolean hasMore, int page) {}
    private final JdbcTemplate jdbc;
    private final AuthenticatedUserProvider auth;
    private final ProductService products;
    private final CustomerService customers;
    private final BillService bills;
    private final SaleRepository sales;
    private final SaleMapper saleMapper;
    public PagedListService(JdbcTemplate jdbc, AuthenticatedUserProvider auth, ProductService products, CustomerService customers, BillService bills, SaleRepository sales, SaleMapper saleMapper) {
        this.jdbc = jdbc; this.auth = auth; this.products = products; this.customers = customers; this.bills = bills; this.sales = sales; this.saleMapper = saleMapper;
    }
    private String normalize(String text) {
        if (text == null) return "";
        if (text.length() > 255) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Busca muito longa.");
        return Normalizer.normalize(text.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
    }
    private String field(String name) { return "translate(lower(coalesce(" + name + ", '')), 'áàâãäéèêëíìîïóòôõöúùûüç', 'aaaaaeeeeiiiiooooouuuuc')"; }
    private <T> Page<T> query(StringBuilder sql, ArrayList<Object> args, int page, String order, Function<Long,T> mapper) {
        if (page < 0 || page > 1000000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Página inválida.");
        sql.append(order).append(" LIMIT 21 OFFSET ?"); args.add(page * 20);
        List<Long> ids = jdbc.queryForList(sql.toString(), Long.class, args.toArray());
        return new Page<>(ids.stream().limit(20).map(mapper).toList(), ids.size() > 20, page);
    }
    public Page<ProductResponseDTO> products(int page, String search, Long brandId, Long categoryId, BigDecimal min, BigDecimal max) {
        if ((min != null && min.signum() < 0) || (max != null && max.signum() < 0) || (min != null && max != null && min.compareTo(max) > 0)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faixa de preço inválida.");
        var sql = new StringBuilder("SELECT p.id FROM products p WHERE p.user_id = ? AND p.deleted_at IS NULL");
        var args = new ArrayList<Object>(); args.add(auth.getCurrentUser().getId());
        String term = normalize(search);
        if (!term.isEmpty()) { sql.append(" AND (strpos(").append(field("p.name")).append(", ?) > 0 OR strpos(").append(field("p.brand_code")).append(", ?) > 0)"); args.add(term); args.add(term); }
        if (brandId != null) { sql.append(" AND p.brand_id = ?"); args.add(brandId); }
        if (categoryId != null) { sql.append(" AND p.category_id = ?"); args.add(categoryId); }
        String price = "(SELECT pr.sale_price FROM prices pr WHERE pr.product_id = p.id ORDER BY pr.created_at DESC, pr.id DESC LIMIT 1)";
        if (min != null) { sql.append(" AND ").append(price).append(" >= ?"); args.add(min); }
        if (max != null) { sql.append(" AND ").append(price).append(" <= ?"); args.add(max); }
        return query(sql, args, page, " ORDER BY lower(p.name), p.id", products::searchById);
    }
    public Page<CustomerResponseDTO> customers(int page, String search) {
        var sql = new StringBuilder("SELECT c.id FROM customers c WHERE c.user_id = ?");
        var args = new ArrayList<Object>(); args.add(auth.getCurrentUser().getId());
        String term = normalize(search);
        if (!term.isEmpty()) { sql.append(" AND strpos(").append(field("c.name")).append(", ?) > 0"); args.add(term); }
        return query(sql, args, page, " ORDER BY lower(c.name), c.id", customers::searchById);
    }
    public Page<SaleResponseDTO> sales(int page, SaleStatus status, LocalDate from, LocalDate to) {
        validateDates(from, to);
        Long userId = auth.getCurrentUser().getId();
        var sql = new StringBuilder("SELECT s.id FROM sales s WHERE s.user_id = ?"); var args = new ArrayList<Object>(); args.add(userId);
        if (status != null) { sql.append(" AND s.status = ?"); args.add(status.name()); }
        if (from != null) { sql.append(" AND s.sale_date >= ?"); args.add(from.atStartOfDay()); }
        if (to != null) { sql.append(" AND s.sale_date < ?"); args.add(to.plusDays(1).atStartOfDay()); }
        return query(sql, args, page, " ORDER BY s.sale_date DESC, s.id DESC", id -> saleMapper.toResponseDTO(sales.findById(id).filter(s -> s.getUser().getId().equals(userId)).orElseThrow()));
    }
    public Page<BillResponseDTO> bills(int page, BillStatus status, LocalDate from, LocalDate to) {
        validateDates(from, to);
        var sql = new StringBuilder("SELECT b.id FROM bills b WHERE b.user_id = ?"); var args = new ArrayList<Object>(); args.add(auth.getCurrentUser().getId());
        if (status != null) { sql.append(" AND b.status = ?"); args.add(status.name()); }
        if (from != null) { sql.append(" AND b.due_date >= ?"); args.add(from); }
        if (to != null) { sql.append(" AND b.due_date <= ?"); args.add(to); }
        return query(sql, args, page, " ORDER BY b.due_date, b.id DESC", bills::searchById);
    }
    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Intervalo de datas inválido.");
    }
}
