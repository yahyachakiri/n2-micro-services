package ma.enset.billing.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Facture. Le client est dans customer-service : seul son id est enregistré ici. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime billingDate;

    @Column(nullable = false)
    private Long customerId;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL)
    private List<ProductItem> items = new ArrayList<>();

    public Bill(Long customerId) {
        this.customerId = customerId;
        this.billingDate = LocalDateTime.now();
    }

    public void addItem(String productId, int quantity, BigDecimal unitPrice) {
        items.add(new ProductItem(this, productId, quantity, unitPrice));
    }

    public BigDecimal getTotal() {
        return items.stream().map(ProductItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
