import java.net.http.HttpClient;

import api.RiotDataGetter;
import com.fasterxml.jackson.databind.ObjectMapper;
import db.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import service.BotService;
import telegram.TelegramBot;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            log.info("Starting Bot...");
            TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
            HttpClient httpClient = HttpClient.newHttpClient();
            ObjectMapper objectMapper = new ObjectMapper();
            String riotAPIkey = System.getenv("RIOT_APIKEY");
            RiotDataGetter riotDataGetter = new RiotDataGetter(riotAPIkey, httpClient, objectMapper);
            DatabaseManager dbManager = DatabaseManager.getInstance();
            BotService botService = new BotService(riotDataGetter, dbManager);
            botService.initExternalData();
            String botToken = System.getenv("BOT_TOKEN");
            TelegramBot telegramBot = new TelegramBot(botToken, botService);
            telegramBotsApi.registerBot(telegramBot);
            log.info("Bot started successfully!");
        } catch (Exception e) {
            log.error("Critical error while starting bot!", e);
        }
    }
}


//руны (не первостепенно)