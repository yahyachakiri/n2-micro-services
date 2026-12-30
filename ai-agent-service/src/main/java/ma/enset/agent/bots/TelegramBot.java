package ma.enset.agent.bots;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

/** Client Telegram. Activé seulement si la variable TELEGRAM_BOT_TOKEN existe. */
@Slf4j
@Component
@ConditionalOnProperty("telegram.bot.token")
public class TelegramBot implements SpringLongPollingBot, LongPollingUpdateConsumer {

    private static final int MAX_LENGTH = 4096;

    private final String token;
    private final BotReplies replies;
    private final TelegramClient client;

    public TelegramBot(@Value("${telegram.bot.token}") String token, BotReplies replies) {
        this.token = token;
        this.replies = replies;
        this.client = new OkHttpTelegramClient(token);
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(List<Update> updates) {
        for (Update update : updates) {
            if (update.hasMessage() && update.getMessage().hasText()) {
                answer(update.getMessage().getChatId(), update.getMessage().getText());
            }
        }
    }

    private void answer(Long chatId, String text) {
        try {
            for (String part : replies.reply("telegram-" + chatId, text, MAX_LENGTH)) {
                client.execute(SendMessage.builder().chatId(chatId).text(part).build());
            }
        } catch (TelegramApiException e) {
            log.error("Message Telegram non envoyé", e);
        }
    }
}
