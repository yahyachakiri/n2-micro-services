package ma.enset.billing.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.billing.dto.BillDetails;
import ma.enset.billing.dto.BillRequest;
import ma.enset.billing.dto.BillSummary;
import ma.enset.billing.service.BillingService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fonctions que l'agent AI peut appeler. */
@Component
@RequiredArgsConstructor
public class BillTools {

    private final BillingService service;

    @Tool(name = "list_bills", description = "Liste les factures avec leur id, date, id du client et total en MAD")
    public List<BillSummary> listBills() {
        return service.list();
    }

    @Tool(name = "get_bill", description = "Donne le détail d'une facture : client, produits et total")
    public BillDetails getBill(@ToolParam(description = "Id de la facture") Long id) {
        return service.get(id);
    }

    @Tool(name = "create_bill", description = "Crée une facture pour un client existant avec des produits existants")
    public BillDetails createBill(@ToolParam(description = "Id du client") Long customerId,
                                  @ToolParam(description = "Produits et quantités, au moins un") List<BillRequest.Item> items) {
        if (items.isEmpty() || items.stream().anyMatch(item -> item.quantity() <= 0)) {
            throw new IllegalArgumentException("Il faut au moins un produit, avec une quantité positive");
        }
        return service.create(new BillRequest(customerId, items));
    }
}
