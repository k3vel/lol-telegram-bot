package model;

public record MenuButtonClick(CommandType commandType, long chatId) implements UserInput {
    public enum CommandType{
        START,
        SERVER_SELECT,
        INPUT_USER,
        USER_PROFILE,
        LIVE_MATCH,
        LAST_MATCH,
        MATCH_HISTORY,
        MASTERY_POINTS,
        SERVER_STATE
    }
}
