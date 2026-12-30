package ma.enset.billing.config;

import ma.enset.billing.mcp.BillTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {

    /** Publie les outils sur le serveur MCP, à l'adresse /mcp. */
    @Bean
    public ToolCallbackProvider mcpTools(BillTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
