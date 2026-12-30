package ma.enset.agent.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

/** Agent conversationnel. Ses outils viennent des serveurs MCP des trois micro-services. */
@Service
public class BillingAgent {

    private static final String INSTRUCTIONS = """
            Tu es l'assistant d'une application de facturation. Réponds dans la langue de l'utilisateur.
            Utilise les outils pour lire ou créer des clients, des produits et des factures.
            N'invente jamais de données : si une information n'est pas dans les outils, dis-le.
            Avant de créer un client, un produit ou une facture, résume ce que tu vas créer et demande confirmation.
            """;

    private final ChatClient chatClient;

    public BillingAgent(ChatClient.Builder builder, ChatMemory memory, ToolCallbackProvider mcpTools) {
        this.chatClient = builder
                .defaultSystem(INSTRUCTIONS)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }

    /** Les messages d'une même conversation partagent la même mémoire. */
    public String chat(String conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
