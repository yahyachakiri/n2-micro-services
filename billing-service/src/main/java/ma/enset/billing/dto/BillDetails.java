package ma.enset.billing.dto;

import ma.enset.billing.model.Customer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Facture complète, avec les données venant des deux autres services. */
public record BillDetails(Long id, LocalDateTime billingDate, Customer customer, List<Line> items, BigDecimal total) {

    public record Line(String productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal amount) {
    }
}
