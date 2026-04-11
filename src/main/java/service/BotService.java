package service;

import api.LeagueDataInterpreter;
import api.RiotApiException;
import api.RiotDataGetter;
import api.dto.*;
import db.DatabaseManager;
import db.SessionNotExistsException;
import model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import telegram.ui.ResponseBuilder;
import telegram.UpdateParser;

import java.io.*;

public class BotService {
    private final RiotDataGetter riotDataGetter;
    private final DatabaseManager dbManager;
    private final Logger log = LoggerFactory.getLogger(BotService.class);

    public BotService(RiotDataGetter riotDataGetter, DatabaseManager dbManager) {
        this.riotDataGetter = riotDataGetter;
        this.dbManager = dbManager;
    }

    public void initExternalData(){
        try {
            log.info("Starting to fetch external data (Champions)...");
            String[] patches= this.riotDataGetter.getPatches();
            DDragonChampionListDto championListDto = this.riotDataGetter.getChampionList(patches[0]);
            LeagueDataInterpreter.initChampions(championListDto);
            log.info("External data initialized successfully!");
        } catch (IOException e) {
            log.error("Network error while getting champion list", e);
            throw new RuntimeException("Bot can not start without champion list");
        } catch (InterruptedException e) {
            log.error("Thread was interrupted during initialization", e);
            Thread.currentThread().interrupt(); //???
        }
    }

    public BotApiMethod<?> handleUpdate(Update update) {
        UserInput input = UpdateParser.parse(update);
        if (input == null) {
            return null;
        }
        log.info("Received {} from chatId: {}", input.getClass().getSimpleName(), input.chatId());
        try {
            return switch (input) {
                case MenuButtonClick menuButtonClick -> switch (menuButtonClick.commandType()) {
                    case MenuButtonClick.CommandType.START -> handleStartCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.INPUT_USER -> handleInputUserCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.SERVER_SELECT -> handleServerSelectCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.USER_PROFILE -> handleProfileCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.LAST_MATCH -> handleLastMatchCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.LIVE_MATCH -> handleLiveMatchCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.MATCH_HISTORY -> handleMatchHistoryCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.MASTERY_POINTS -> handleMasteryPointsCommand(menuButtonClick);
                    case MenuButtonClick.CommandType.SERVER_STATE -> handleServerStatusCommand(menuButtonClick);
                };
                case SummonerInput summonerInput -> handleUserText(summonerInput);
                case InlineButtonClick inlineButtonClick -> handleInlineButtonClick(inlineButtonClick);
            };
        } catch (RiotApiException e) {
            log.warn("Riot API Warning for chatId {}: {}", input.chatId(), e.getMessage());
            return ResponseBuilder.buildRiotApiExceptionWarning(input.chatId(), e);
        } catch (IOException e) {
            log.error("Network IO Error for chatId {}", input.chatId(), e);
            return ResponseBuilder.buildIoExceptionWarning(input.chatId());
        } catch (InterruptedException e) {
            log.error("Thread Interrupted for chatId {}", input.chatId(), e);
            return ResponseBuilder.buildInterruptedExceptionWarning(input.chatId());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid user input from chatId {}: {}", input.chatId(), e.getMessage());
            return ResponseBuilder.buildBadInputWarning(input.chatId());
        } catch (SessionNotExistsException e) {
            log.info("Session not found for chatId {}. Redirecting to /start", input.chatId());
            MenuButtonClick fakeClick = new MenuButtonClick(null, input.chatId());
            return this.handleStartCommand(fakeClick);
        }
    }

    //====================== PRIVATE METHODS ==========================================================

    private SendMessage handleStartCommand(MenuButtonClick menuButtonClick) {
        long chatId = menuButtonClick.chatId();
        SessionInfo sessionInfo = this.dbManager.getSession(chatId);
        if (sessionInfo == null) {
            sessionInfo = new SessionInfo(null, null, null, "euw1");
            if (!this.dbManager.addSession(chatId, sessionInfo))
                throw new RuntimeException("Bot can not add session");
        }
        if (sessionInfo.puuid() != null) {
            return ResponseBuilder.buildJustMenu(chatId);
        }
        return ResponseBuilder.buildStart(menuButtonClick.chatId());
    }

    private SendMessage handleInputUserCommand(MenuButtonClick menuButtonClick) {
        return ResponseBuilder.buildInputInvitation(menuButtonClick.chatId());
    }

    private SendMessage handleUserText(SummonerInput summonerInput)
            throws RiotApiException, IOException, InterruptedException, IllegalArgumentException, SessionNotExistsException {
        long chatId = summonerInput.chatId();
        SessionInfo sessionInfo = this.getValidatedSession(chatId);
        ParsedSummoner parsedSummoner = this.parseSummoner(summonerInput.text());
        AccountDto accDto = this.riotDataGetter.getAccountByName(sessionInfo.server(), parsedSummoner.gameName, parsedSummoner.tagLine);
        if (!this.dbManager.updateSummoner(chatId, accDto.puuid, parsedSummoner.gameName, parsedSummoner.tagLine))
            throw new RuntimeException("Bot can not update summoner");
        return ResponseBuilder.buildInputApproval(summonerInput.chatId());
    }

    private SendMessage handleServerSelectCommand(MenuButtonClick menuButtonClick) {
        return ResponseBuilder.buildServerSelect(menuButtonClick.chatId());
    }

    private EditMessageText handleInlineButtonClick(InlineButtonClick inlineButtonClick) {
        long chatId = inlineButtonClick.chatId();
        String server = inlineButtonClick.callbackData();
        if (!this.dbManager.updateServer(chatId,server))
            throw new RuntimeException("Bot can not update server");
        return ResponseBuilder.buildServerSelectApproval(inlineButtonClick.chatId(),
                inlineButtonClick.callbackData(),
                inlineButtonClick.messageId());
    }

    private SendMessage handleProfileCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        if (sessionInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        RankedStatsDto[] ranked_dtos = this.riotDataGetter.getRankedStats(sessionInfo.server(), sessionInfo.puuid());
        SummonerDto summoner_dto = this.riotDataGetter.getSummoner(sessionInfo.server(), sessionInfo.puuid());
        return ResponseBuilder.buildProfile(menuButtonClick.chatId(), sessionInfo, ranked_dtos, summoner_dto);
    }

    private SendMessage handleLiveMatchCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        if (sessionInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        LiveMatchDto liveMatchDto = this.riotDataGetter.getLiveMatch(sessionInfo.server(), sessionInfo.puuid());
        if (liveMatchDto == null) {
            return ResponseBuilder.buildPlayerIsOfflineWarning(menuButtonClick.chatId());
        }
        return ResponseBuilder.buildLiveMatch(menuButtonClick.chatId(), sessionInfo, liveMatchDto);
    }

    private SendMessage handleLastMatchCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        if (sessionInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        String[] matchIds = this.riotDataGetter.getMatchHistory(sessionInfo.server(), sessionInfo.puuid(), 1);
        if (matchIds.length == 0) {
            return ResponseBuilder.buildEmptyMatchHistoryWarning(menuButtonClick.chatId());
        }
        MatchDto lastMatchDto = this.riotDataGetter.getMatch(sessionInfo.server(), matchIds[0]);
        return ResponseBuilder.buildLastMatch(menuButtonClick.chatId(), sessionInfo, lastMatchDto);
    }

    private SendMessage handleMatchHistoryCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        if (sessionInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        String[] matchIds = this.riotDataGetter.getMatchHistory(sessionInfo.server(), sessionInfo.puuid(), 10);
        if (matchIds.length == 0) {
            return ResponseBuilder.buildEmptyMatchHistoryWarning(menuButtonClick.chatId());
        }
        MatchDto[] matchHistory = new MatchDto[matchIds.length];
        for (int i = 0; i < matchIds.length; i++) {
            matchHistory[i] = this.riotDataGetter.getMatch(sessionInfo.server(), matchIds[i]);
        }
        return ResponseBuilder.buildMatchHistory(menuButtonClick.chatId(), sessionInfo, matchHistory);
    }

    private SendMessage handleMasteryPointsCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        if (sessionInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        ChampMasteryDto[] masterys = this.riotDataGetter.getChampMastery(sessionInfo.server(), sessionInfo.puuid(), 10);
        return ResponseBuilder.buildChampMastery(menuButtonClick.chatId(), sessionInfo, masterys);
    }

    private SendMessage handleServerStatusCommand(MenuButtonClick menuButtonClick)
            throws RiotApiException, IOException, InterruptedException, SessionNotExistsException {
        SessionInfo sessionInfo = this.getValidatedSession(menuButtonClick.chatId());
        ServerStatusDto serverStatusDto = this.riotDataGetter.getServerStatus(sessionInfo.server());
        return ResponseBuilder.buildServerStatus(menuButtonClick.chatId(), serverStatusDto);

    }

    private record ParsedSummoner(String gameName, String tagLine) {}

    private ParsedSummoner parseSummoner(String text) {
        String cleanText = text.trim();
        int hashIndex = cleanText.indexOf('#');
        if (hashIndex == -1 || hashIndex == cleanText.length() - 1) {
            throw new IllegalArgumentException("Неверный формат ввода");
        }
        String gameName = cleanText.substring(0, hashIndex).trim();
        String tagLine = cleanText.substring(hashIndex + 1).trim();
        return new ParsedSummoner(gameName, tagLine);
    }

    private SessionInfo getValidatedSession(long chatId) throws SessionNotExistsException {
        SessionInfo sessionInfo = this.dbManager.getSession(chatId);
        if (sessionInfo == null) {
            throw new SessionNotExistsException();
        }
        return sessionInfo;
    }
}
