package ma.enset.agent.bots;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Activé seulement si la variable DISCORD_BOT_TOKEN existe. */
@Configuration
@ConditionalOnProperty("discord.bot.token")
public class DiscordConfig {

    @Bean(destroyMethod = "shutdown")
    public JDA discord(@Value("${discord.bot.token}") String token, BotReplies replies) {
        return JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(new DiscordBot(replies))
                .build();
    }
}
