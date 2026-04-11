package telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import service.BotService;

public class TelegramBot extends TelegramLongPollingBot {
    private BotService botService;
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    public TelegramBot(String botToken, BotService botService) {
        super(botToken);
        this.botService = botService;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasCallbackQuery()) {
            AnswerCallbackQuery closeBtn = new AnswerCallbackQuery();
            closeBtn.setCallbackQueryId(update.getCallbackQuery().getId());
            try {
                execute(closeBtn);
            }
            catch (TelegramApiException e) {
                log.warn("Error while answering callback query", e);
            }
        }

        if ((update.hasMessage() && update.getMessage().hasText()) || update.hasCallbackQuery()) {
            BotApiMethod<?> message = this.botService.handleUpdate(update);
            try {
                this.execute(message);
            } catch (TelegramApiException e) {
                log.error("Error while executing message", e);
            }
        }
    }

    @Override
    public String getBotUsername() {
        return "kevel_lol1_bot";
    }
}
