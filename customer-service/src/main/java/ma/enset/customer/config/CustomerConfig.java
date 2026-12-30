package ma.enset.customer.config;

import ma.enset.customer.entities.Customer;
import ma.enset.customer.mcp.CustomerTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@Configuration
public class CustomerConfig {

    /** Ajoute l'id dans les réponses JSON de Spring Data REST. */
    @Bean
    public RepositoryRestConfigurer exposeIds() {
        return RepositoryRestConfigurer.withConfig(config -> config.exposeIdsFor(Customer.class));
    }

    /** Publie les outils sur le serveur MCP, à l'adresse /mcp. */
    @Bean
    public ToolCallbackProvider mcpTools(CustomerTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
