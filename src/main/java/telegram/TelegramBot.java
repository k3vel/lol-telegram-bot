package telegram;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import service.BotService;

public class TelegramBot extends TelegramLongPollingBot {
    private BotService botService;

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
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }

        if ((update.hasMessage() && update.getMessage().hasText()) || update.hasCallbackQuery()) {
            BotApiMethod<?> message = this.botService.handleUpdate(update);
            try {
                this.execute(message);
            } catch (TelegramApiException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public String getBotUsername() {
        return "kevel_lol1_bot";
    }
}
