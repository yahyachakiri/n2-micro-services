package ma.enset.billing.service;

import ma.enset.billing.dto.BillDetails;
import ma.enset.billing.dto.BillRequest;
import ma.enset.billing.feign.CustomerRestClient;
import ma.enset.billing.feign.ProductRestClient;
import ma.enset.billing.model.Customer;
import ma.enset.billing.model.Product;
import ma.enset.billing.repository.BillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private BillRepository repository;
    @Mock
    private CustomerRestClient customers;
    @Mock
    private ProductRestClient products;
    @InjectMocks
    private BillingService service;

    @Test
    void createUsesCurrentPricesAndComputesTotal() {
        when(customers.getCustomer(1L)).thenReturn(new Customer(1L, "Amine", "amine@example.com"));
        when(products.getProduct("p1")).thenReturn(new Product("p1", "Clavier", new BigDecimal("250.00"), 40));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

        BillDetails bill = service.create(new BillRequest(1L, List.of(new BillRequest.Item("p1", 3))));

        assertThat(bill.total()).isEqualByComparingTo("750.00");
        assertThat(bill.customer().name()).isEqualTo("Amine");
        assertThat(bill.items()).singleElement()
                .satisfies(line -> assertThat(line.productName()).isEqualTo("Clavier"));
    }

    @Test
    void nothingIsSavedWhenAServiceFails() {
        when(customers.getCustomer(9L)).thenThrow(new IllegalStateException("introuvable"));

        assertThatThrownBy(() -> service.create(new BillRequest(9L, List.of(new BillRequest.Item("p1", 1)))))
                .isInstanceOf(IllegalStateException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void unknownBill() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(5L)).isInstanceOf(BillNotFoundException.class);
    }
}
