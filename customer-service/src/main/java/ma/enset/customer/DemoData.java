package ma.enset.customer;

import lombok.RequiredArgsConstructor;
import ma.enset.customer.entities.Customer;
import ma.enset.customer.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Données de démonstration, car la base H2 est en mémoire. */
@Component
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {

    private final CustomerRepository repository;

    @Override
    public void run(String... args) {
        repository.saveAll(List.of(
                Customer.builder().name("Amine").email("amine@example.com").build(),
                Customer.builder().name("Salma").email("salma@example.com").build(),
                Customer.builder().name("Imane").email("imane@example.com").build()));
    }
}
