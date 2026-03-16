package telegram;

import model.InlineButtonClick;
import model.MenuButtonClick;
import model.SummonerInput;
import model.UserInput;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import telegram.ui.KeyboardBuilder;

public class UpdateParser {
    public static UserInput parse(Update update) {
        System.out.println("Parser got an update.");
        if (update.hasMessage() && update.getMessage().hasText()) {
            Message message = update.getMessage();
            long chatId = message.getChatId();
            String text = message.getText();
            return switch (text) {
                case "/start" -> new MenuButtonClick(MenuButtonClick.CommandType.START, chatId);
                case KeyboardBuilder.SEARCH_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.INPUT_USER, chatId);
                case KeyboardBuilder.SERVER_SELECT_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.SERVER_SELECT, chatId);
                case KeyboardBuilder.PROFILE_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.USER_PROFILE, chatId);
                case KeyboardBuilder.LIVE_MATCH_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.LIVE_MATCH, chatId);
                case KeyboardBuilder.LAST_MATCH_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.LAST_MATCH, chatId);
                case KeyboardBuilder.HISTORY_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.MATCH_HISTORY, chatId);
                case KeyboardBuilder.MASTERY_POINTS_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.MASTERY_POINTS, chatId);
                case KeyboardBuilder.SERVER_STATUS_BUTTON -> new MenuButtonClick(MenuButtonClick.CommandType.SERVER_STATE, chatId);
                default -> new SummonerInput(chatId, text);
            };
        }
        else if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            String text = callbackQuery.getData();
            long chatId = callbackQuery.getMessage().getChatId();
            int messageId = callbackQuery.getMessage().getMessageId();
            return new InlineButtonClick(chatId, text, messageId);
        }
        else
            return null;
    }
}
