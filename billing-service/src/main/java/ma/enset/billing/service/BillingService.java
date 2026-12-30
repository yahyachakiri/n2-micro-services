package ma.enset.billing.service;

import lombok.RequiredArgsConstructor;
import ma.enset.billing.dto.BillDetails;
import ma.enset.billing.dto.BillRequest;
import ma.enset.billing.dto.BillSummary;
import ma.enset.billing.entities.Bill;
import ma.enset.billing.feign.CustomerRestClient;
import ma.enset.billing.feign.ProductRestClient;
import ma.enset.billing.model.Product;
import ma.enset.billing.repository.BillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Couche métier, utilisée par l'API REST et par les outils MCP. */
@Service
@RequiredArgsConstructor
public class BillingService {

    private final BillRepository repository;
    private final CustomerRestClient customers;
    private final ProductRestClient products;

    public List<BillSummary> list() {
        return repository.findAll().stream()
                .map(bill -> new BillSummary(bill.getId(), bill.getBillingDate(), bill.getCustomerId(), bill.getTotal()))
                .toList();
    }

    public BillDetails get(Long id) {
        return details(repository.findById(id).orElseThrow(() -> new BillNotFoundException(id)));
    }

    /** Feign lève une erreur si le client ou un produit n'existe pas : la facture n'est alors pas créée. */
    public BillDetails create(BillRequest request) {
        Bill bill = new Bill(customers.getCustomer(request.customerId()).id());
        for (BillRequest.Item item : request.items()) {
            Product product = products.getProduct(item.productId());
            bill.addItem(product.id(), item.quantity(), product.price());
        }
        return details(repository.save(bill));
    }

    private BillDetails details(Bill bill) {
        List<BillDetails.Line> lines = bill.getItems().stream()
                .map(item -> new BillDetails.Line(
                        item.getProductId(),
                        products.getProduct(item.getProductId()).name(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getAmount()))
                .toList();
        return new BillDetails(bill.getId(), bill.getBillingDate(),
                customers.getCustomer(bill.getCustomerId()), lines, bill.getTotal());
    }
}
