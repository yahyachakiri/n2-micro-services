package ma.enset.agent.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import ma.enset.agent.agent.BillingAgent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final BillingAgent agent;

    @PostMapping("/api/chat")
    public ChatReply chat(@Valid @RequestBody ChatRequest request) {
        return new ChatReply(agent.chat("web-" + request.conversationId(), request.message()));
    }

    public record ChatRequest(@NotBlank String conversationId, @NotBlank String message) {
    }

    public record ChatReply(String reply) {
    }
}
