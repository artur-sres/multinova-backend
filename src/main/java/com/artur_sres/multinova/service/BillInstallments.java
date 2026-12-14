package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.Bill;
import com.artur_sres.multinova.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class BillInstallments {
    private BillInstallments() {}

    static List<Bill> create(User user, String name, String description, BigDecimal amount, LocalDate firstDue, int count) {
        if (count < 1 || count > 120 || firstDue == null || amount == null || amount.signum() <= 0 || amount.scale() > 2)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um valor válido, vencimento e de 1 a 120 parcelas.");
        long cents;
        try { cents = amount.movePointRight(2).longValueExact(); }
        catch (ArithmeticException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valor inválido."); }
        if (cents < count) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada parcela deve ser de pelo menos R$ 0,01.");
        List<Bill> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Bill bill = new Bill();
            bill.setUser(user);
            String suffix = " (" + (i + 1) + "/" + count + ")";
            bill.setName(count == 1 ? name : name.substring(0, Math.min(name.length(), 255 - suffix.length())) + suffix);
            bill.setDescription(description);
            bill.setAmount(BigDecimal.valueOf(cents / count + (i < cents % count ? 1 : 0), 2).setScale(2, RoundingMode.UNNECESSARY));
            bill.setDueDate(firstDue.plusMonths(i));
            result.add(bill);
        }
        return result;
    }
}
