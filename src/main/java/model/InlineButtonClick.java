package model;

public record InlineButtonClick(long chatId, String callbackData, int messageId) implements UserInput {}
