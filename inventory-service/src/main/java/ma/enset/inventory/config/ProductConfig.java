package ma.enset.inventory.config;

import ma.enset.inventory.entities.Product;
import ma.enset.inventory.mcp.ProductTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@Configuration
public class ProductConfig {

    /** Ajoute l'id dans les réponses JSON de Spring Data REST. */
    @Bean
    public RepositoryRestConfigurer exposeIds() {
        return RepositoryRestConfigurer.withConfig(config -> config.exposeIdsFor(Product.class));
    }

    /** Publie les outils sur le serveur MCP, à l'adresse /mcp. */
    @Bean
    public ToolCallbackProvider mcpTools(ProductTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
