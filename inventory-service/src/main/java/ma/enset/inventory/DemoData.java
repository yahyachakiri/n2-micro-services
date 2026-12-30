package ma.enset.inventory;

import lombok.RequiredArgsConstructor;
import ma.enset.inventory.entities.Product;
import ma.enset.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Données de démonstration, car la base H2 est en mémoire. */
@Component
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {

    private final ProductRepository repository;

    @Override
    public void run(String... args) {
        repository.saveAll(List.of(
                Product.builder().name("Ordinateur").price(new BigDecimal("8500.00")).quantity(12).build(),
                Product.builder().name("Imprimante").price(new BigDecimal("1900.00")).quantity(7).build(),
                Product.builder().name("Clavier").price(new BigDecimal("250.00")).quantity(40).build()));
    }
}
