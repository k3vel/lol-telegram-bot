package service;

import api.LeagueDataInterpreter;
import api.RiotApiException;
import api.RiotDataGetter;
import api.dto.*;
import model.*;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import telegram.ui.ResponseBuilder;
import telegram.UpdateParser;

import java.io.*;
import java.util.concurrent.ConcurrentHashMap;

public class BotService {
    private final RiotDataGetter riotDataGetter;
    private ConcurrentHashMap<Long,SummonerInfo> userSessions;
    private static final String SESSIONS_FILE = "User Sessions.dat";

    public BotService(RiotDataGetter riotDataGetter) {
        this.riotDataGetter = riotDataGetter;
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SESSIONS_FILE));
            this.userSessions = (ConcurrentHashMap<Long, SummonerInfo>) ois.readObject();
            ois.close();
        }
        catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            this.userSessions = new ConcurrentHashMap<>();
        }
    }

    public void initExternalData(){
        try {
            String[] patches= this.riotDataGetter.getPatches();
            DDragonChampionListDto championListDto = this.riotDataGetter.getChampionList(patches[0]);
            LeagueDataInterpreter.initChampions(championListDto);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Network error while getting champion list");
            throw new RuntimeException("Bot can not start without champion list");
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt(); //???
        }
    }

    public BotApiMethod<?> handleUpdate(Update update){
        System.out.println("service.BotService got an update");
        UserInput input = UpdateParser.parse(update);
        if (input == null) {
            System.out.println("Update has no correct input");
            return null;
        }
        return switch (input){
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
    }

    //====================== ВСПОМОГАТЕЛЬНАЯ ФУНКЦИОНАЛЬНОСТЬ ==========================================================

    private void saveUserSessions() {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SESSIONS_FILE));
            oos.writeObject(this.userSessions);
            oos.close();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private SendMessage handleStartCommand(MenuButtonClick menuButtonClick) {
        long chatId = menuButtonClick.chatId();
        SummonerInfo summonerInfo = this.userSessions.computeIfAbsent(chatId, key -> new SummonerInfo(null, null, null, "euw1")); //?
        this.saveUserSessions();
        if (summonerInfo.puuid() != null) {
            return ResponseBuilder.buildJustMenu(chatId);
        }
        return ResponseBuilder.buildStart(menuButtonClick.chatId());
    }

    private SendMessage handleInputUserCommand(MenuButtonClick menuButtonClick) {
        return ResponseBuilder.buildInputInvitation(menuButtonClick.chatId());
    }

    private SendMessage handleUserText(SummonerInput summonerInput) {
        long chatId = summonerInput.chatId();
        SummonerInfo summonerInfo = this.userSessions.get(chatId);
        if (summonerInfo == null) {
            MenuButtonClick fakeClick = new MenuButtonClick(null, summonerInput.chatId());
            return this.handleStartCommand(fakeClick);
        }
        try {
            ParsedSummoner parsedSummoner = this.parseSummoner(summonerInput.text());
            AccountDto accDto = this.riotDataGetter.getAccountByName(summonerInfo.server(), parsedSummoner.gameName, parsedSummoner.tagLine);
            this.userSessions.put(chatId, new SummonerInfo(accDto.puuid, parsedSummoner.gameName, parsedSummoner.tagLine, summonerInfo.server()));
            this.saveUserSessions();
            return ResponseBuilder.buildInputApproval(summonerInput.chatId());
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(summonerInput.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(summonerInput.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(summonerInput.chatId());
        }
        catch (IllegalArgumentException e) {
            return ResponseBuilder.buildBadInputWarning(summonerInput.chatId());
        }
    }

    private SendMessage handleServerSelectCommand(MenuButtonClick menuButtonClick) {
        return ResponseBuilder.buildServerSelect(menuButtonClick.chatId());
    }

    private EditMessageText handleInlineButtonClick(InlineButtonClick inlineButtonClick) {
        long chatId = inlineButtonClick.chatId();
        String server = inlineButtonClick.callbackData();
        SummonerInfo summonerInfo = this.userSessions.get(chatId);
        String puuid = (summonerInfo == null) ? null : summonerInfo.puuid();
        String gameName = (summonerInfo == null) ? null : summonerInfo.gameName();
        String tagLine = (summonerInfo == null) ? null : summonerInfo.tagLine();
        this.userSessions.put(chatId, new SummonerInfo(puuid, gameName, tagLine, server));
        this.saveUserSessions();
        return ResponseBuilder.buildServerSelectApproval(inlineButtonClick.chatId(),
                inlineButtonClick.callbackData(),
                inlineButtonClick.messageId());
    }

    private SendMessage handleProfileCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        if (summonerInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        try {
            RankedStatsDto[] ranked_dtos = this.riotDataGetter.getRankedStats(summonerInfo.server(), summonerInfo.puuid());
            SummonerDto summoner_dto = this.riotDataGetter.getSummoner(summonerInfo.server(), summonerInfo.puuid());
            return ResponseBuilder.buildProfile(menuButtonClick.chatId(), summonerInfo, ranked_dtos, summoner_dto);
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }
    }

    private SendMessage handleLiveMatchCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        if (summonerInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        try {
            LiveMatchDto liveMatchDto = this.riotDataGetter.getLiveMatch(summonerInfo.server(), summonerInfo.puuid());
            return ResponseBuilder.buildLiveMatch(menuButtonClick.chatId(), summonerInfo, liveMatchDto);
        }
        catch (RiotApiException e){
            if (e.getStatusCode() == 404)
                return ResponseBuilder.buildPlayerIsOfflineWarning(menuButtonClick.chatId());
            else
                return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }
    }

    private SendMessage handleLastMatchCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        if (summonerInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        try {
            String[] matchIds = this.riotDataGetter.getMatchHistory(summonerInfo.server(), summonerInfo.puuid(), 1);
            if (matchIds.length == 0) {
                return ResponseBuilder.buildEmptyMatchHistoryWarning(menuButtonClick.chatId());
            }
            MatchDto lastMatchDto = this.riotDataGetter.getMatch(summonerInfo.server(), matchIds[0]);
            return ResponseBuilder.buildLastMatch(menuButtonClick.chatId(), summonerInfo, lastMatchDto);
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }
    }

    private SendMessage handleMatchHistoryCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        if (summonerInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        try {
            String[] matchIds = this.riotDataGetter.getMatchHistory(summonerInfo.server(), summonerInfo.puuid(), 10);
            if (matchIds.length == 0) {
                return ResponseBuilder.buildEmptyMatchHistoryWarning(menuButtonClick.chatId());
            }
            MatchDto[] matchHistory = new MatchDto[matchIds.length];
            for (int i = 0; i < matchIds.length; i++) {
                matchHistory[i] = this.riotDataGetter.getMatch(summonerInfo.server(), matchIds[i]);
            }
            return ResponseBuilder.buildMatchHistory(menuButtonClick.chatId(), summonerInfo, matchHistory);
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }
    }

    private SendMessage handleMasteryPointsCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        if (summonerInfo.puuid() == null) {
            return ResponseBuilder.buildInputInvitationInstead(menuButtonClick.chatId());
        }
        try {
            ChampMasteryDto[] masterys = this.riotDataGetter.getChampMastery(summonerInfo.server(), summonerInfo.puuid(), 10);
            return ResponseBuilder.buildChampMastery(menuButtonClick.chatId(), summonerInfo, masterys);
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }
    }

    private SendMessage handleServerStatusCommand(MenuButtonClick menuButtonClick) {
        SummonerInfo summonerInfo = this.userSessions.get(menuButtonClick.chatId());
        if (summonerInfo == null) {
            return this.handleStartCommand(menuButtonClick);
        }
        try {
            ServerStatusDto serverStatusDto = this.riotDataGetter.getServerStatus(summonerInfo.server());
            return ResponseBuilder.buildServerStatus(menuButtonClick.chatId(), serverStatusDto);
        }
        catch (RiotApiException e){
            return ResponseBuilder.buildRiotApiExceptionWarning(menuButtonClick.chatId(), e);
        }
        catch (IOException e){
            e.printStackTrace();
            return ResponseBuilder.buildIoExceptionWarning(menuButtonClick.chatId());
        }
        catch (InterruptedException interruptedException){
            interruptedException.printStackTrace();
            return ResponseBuilder.buildInterruptedExceptionWarning(menuButtonClick.chatId());
        }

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
}
