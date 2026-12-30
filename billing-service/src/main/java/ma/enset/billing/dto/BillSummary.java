package ma.enset.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BillSummary(Long id, LocalDateTime billingDate, Long customerId, BigDecimal total) {
}
