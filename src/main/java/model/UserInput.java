package model;

public sealed interface UserInput permits SummonerInput, InlineButtonClick, MenuButtonClick {
    long chatId();
}
