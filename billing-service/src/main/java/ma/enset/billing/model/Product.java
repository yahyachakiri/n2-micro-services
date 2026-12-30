package ma.enset.billing.model;

import java.math.BigDecimal;

/** Produit reçu de inventory-service. */
public record Product(String id, String name, BigDecimal price, int quantity) {
}
