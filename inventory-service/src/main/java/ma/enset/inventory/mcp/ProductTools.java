package ma.enset.inventory.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.inventory.entities.Product;
import ma.enset.inventory.repository.ProductRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Fonctions que l'agent AI peut appeler. */
@Component
@RequiredArgsConstructor
public class ProductTools {

    private final ProductRepository repository;

    @Tool(name = "list_products", description = "Liste tous les produits avec leur id, nom, prix en MAD et quantité en stock")
    public List<Product> listProducts() {
        return repository.findAll();
    }

    @Tool(name = "create_product", description = "Ajoute un produit au catalogue")
    public Product createProduct(@ToolParam(description = "Nom du produit") String name,
                                 @ToolParam(description = "Prix unitaire en MAD") BigDecimal price,
                                 @ToolParam(description = "Quantité en stock") int quantity) {
        return repository.save(Product.builder().name(name).price(price).quantity(quantity).build());
    }
}
