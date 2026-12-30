package ma.enset.customer.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.customer.entities.Customer;
import ma.enset.customer.repository.CustomerRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fonctions que l'agent AI peut appeler. */
@Component
@RequiredArgsConstructor
public class CustomerTools {

    private final CustomerRepository repository;

    @Tool(name = "list_customers", description = "Liste tous les clients avec leur id, nom et email")
    public List<Customer> listCustomers() {
        return repository.findAll();
    }

    @Tool(name = "create_customer", description = "Crée un nouveau client")
    public Customer createCustomer(@ToolParam(description = "Nom du client") String name,
                                   @ToolParam(description = "Email du client") String email) {
        return repository.save(Customer.builder().name(name).email(email).build());
    }
}
