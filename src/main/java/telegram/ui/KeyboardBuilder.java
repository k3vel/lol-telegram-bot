package telegram.ui;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

public class KeyboardBuilder {
    public static final String SEARCH_BUTTON = "🔎 Ввести игрока";
    public static final String SERVER_SELECT_BUTTON = "🌐 Выбрать сервер";
    public static final String PROFILE_BUTTON = "👤 Профиль";
    public static final String LIVE_MATCH_BUTTON = "⚔ Live матч";
    public static final String LAST_MATCH_BUTTON = "🕗 Ласт матч";
    public static final String HISTORY_BUTTON = "🗂 История";
    public static final String MASTERY_POINTS_BUTTON = "🎖 Топ мастерки";
    public static final String SERVER_STATUS_BUTTON = "🛠 Состояние сервера";

    public static ReplyKeyboardMarkup getMainKeyboard() {
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setSelective(true);
        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(false);

        List<KeyboardRow> keyboardRows = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton(SEARCH_BUTTON));
        row1.add(new KeyboardButton(SERVER_SELECT_BUTTON));
        keyboardRows.add(row1);

        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton(PROFILE_BUTTON));
        row2.add(new KeyboardButton(LIVE_MATCH_BUTTON));
        keyboardRows.add(row2);

        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton(LAST_MATCH_BUTTON));
        row3.add(new KeyboardButton(HISTORY_BUTTON));
        keyboardRows.add(row3);

        KeyboardRow row4 = new KeyboardRow();
        row4.add(new KeyboardButton(MASTERY_POINTS_BUTTON));
        row4.add(new KeyboardButton(SERVER_STATUS_BUTTON));
        keyboardRows.add(row4);

        keyboard.setKeyboard(keyboardRows);
        return keyboard;
    }

    public static InlineKeyboardMarkup getServerSelectionKeyboard() {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboardButtons = new ArrayList<>();
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton button1 = new InlineKeyboardButton();
        button1.setText("EUW");
        button1.setCallbackData("euw1");
        row1.add(button1);
        keyboardButtons.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton button2 = new InlineKeyboardButton();
        button2.setText("EUNE");
        button2.setCallbackData("eun1");
        row2.add(button2);
        InlineKeyboardButton button3 = new InlineKeyboardButton();
        button3.setText("RU");
        button3.setCallbackData("ru");
        row2.add(button3);
        keyboardButtons.add(row2);

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        InlineKeyboardButton button4 = new InlineKeyboardButton();
        button4.setText("NA");
        button4.setCallbackData("na1");
        row3.add(button4);
        InlineKeyboardButton button5 = new InlineKeyboardButton();
        button5.setText("LAN");
        button5.setCallbackData("la1");
        row3.add(button5);
        keyboardButtons.add(row3);

        List<InlineKeyboardButton> row4 = new ArrayList<>();
        InlineKeyboardButton button6 = new InlineKeyboardButton();
        button6.setText("LAS");
        button6.setCallbackData("la2");
        row4.add(button6);
        InlineKeyboardButton button7 = new InlineKeyboardButton();
        button7.setText("BR");
        button7.setCallbackData("br1");
        row4.add(button7);
        keyboardButtons.add(row4);

        List<InlineKeyboardButton> row5 = new ArrayList<>();
        InlineKeyboardButton button8 = new InlineKeyboardButton();
        button8.setText("TR");
        button8.setCallbackData("tr1");
        row5.add(button8);
        InlineKeyboardButton button9 = new InlineKeyboardButton();
        button9.setText("ME");
        button9.setCallbackData("me1");
        row5.add(button9);
        keyboardButtons.add(row5);

        List<InlineKeyboardButton> row6 = new ArrayList<>();
        InlineKeyboardButton button10 = new InlineKeyboardButton();
        button10.setText("JP");
        button10.setCallbackData("jp1");
        row6.add(button10);
        InlineKeyboardButton button11 = new InlineKeyboardButton();
        button11.setText("KR");
        button11.setCallbackData("kr");
        row6.add(button11);
        keyboardButtons.add(row6);

        List<InlineKeyboardButton> row7 = new ArrayList<>();
        InlineKeyboardButton button12 = new InlineKeyboardButton();
        button12.setText("TW");
        button12.setCallbackData("tw2");
        row7.add(button12);
        InlineKeyboardButton button13 = new InlineKeyboardButton();
        button13.setText("VN");
        button13.setCallbackData("vn2");
        row7.add(button13);
        keyboardButtons.add(row7);

        List<InlineKeyboardButton> row8 = new ArrayList<>();
        InlineKeyboardButton button14 = new InlineKeyboardButton();
        button14.setText("OCE");
        button14.setCallbackData("oc1");
        row8.add(button14);
        InlineKeyboardButton button15 = new InlineKeyboardButton();
        button15.setText("SEA");
        button15.setCallbackData("sg2");
        row8.add(button15);
        keyboardButtons.add(row8);

        keyboardMarkup.setKeyboard(keyboardButtons);
        return keyboardMarkup;
    }
}
