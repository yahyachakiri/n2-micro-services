package ma.enset.agent.bots;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.agent.agent.BillingAgent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Partie commune aux bots Telegram et Discord. */
@Slf4j
@Component
@RequiredArgsConstructor
public class BotReplies {

    private final BillingAgent agent;

    /** Réponse de l'agent, découpée selon la taille maximale d'un message. */
    public List<String> reply(String conversationId, String message, int maxLength) {
        String reply;
        try {
            reply = agent.chat(conversationId, message);
        } catch (RuntimeException e) {
            log.error("L'agent n'a pas pu répondre", e);
            reply = null;
        }
        if (reply == null || reply.isBlank()) {
            reply = "Désolé, je ne peux pas répondre pour le moment.";
        }
        List<String> parts = new ArrayList<>();
        for (int start = 0; start < reply.length(); start += maxLength) {
            parts.add(reply.substring(start, Math.min(reply.length(), start + maxLength)));
        }
        return parts;
    }
}
