package ma.enset.agent.bots;

import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

/** Client Discord. Répond aux messages privés, et dans un salon quand on le mentionne. */
@RequiredArgsConstructor
public class DiscordBot extends ListenerAdapter {

    private static final int MAX_LENGTH = 2000;

    private final BotReplies replies;

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        var self = event.getJDA().getSelfUser();
        boolean mentioned = event.getMessage().getMentions().isMentioned(self);
        if (event.getAuthor().isBot() || (event.isFromGuild() && !mentioned)) {
            return;
        }
        String text = event.getMessage().getContentRaw().replace(self.getAsMention(), "").strip();
        if (text.isEmpty()) {
            return;
        }
        // L'appel à l'agent est lent : il ne doit pas bloquer le thread de Discord
        Thread.startVirtualThread(() -> {
            for (String part : replies.reply("discord-" + event.getChannel().getId(), text, MAX_LENGTH)) {
                event.getChannel().sendMessage(part).queue();
            }
        });
    }
}
