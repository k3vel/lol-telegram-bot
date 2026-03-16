//package main.java;

import java.net.http.HttpClient;

import api.RiotDataGetter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import service.BotService;
import telegram.TelegramBot;

public class Main {
    public static void main(String[] args) throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        HttpClient httpClient = HttpClient.newHttpClient();
        ObjectMapper objectMapper = new ObjectMapper();
        String riotAPIkey = System.getenv("RIOT_APIKEY");
        RiotDataGetter riotDataGetter = new RiotDataGetter(riotAPIkey, httpClient, objectMapper);
        BotService botService = new BotService(riotDataGetter);
        botService.initExternalData();
        String botToken = System.getenv("BOT_TOKEN");
        TelegramBot telegramBot = new TelegramBot(botToken, botService);
        telegramBotsApi.registerBot(telegramBot);
    }
}


//руны (не первостепенно)
//база данных
//в гемини замечания