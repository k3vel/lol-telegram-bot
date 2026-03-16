package telegram.ui;

import api.LeagueDataInterpreter;
import api.RiotApiException;
import api.dto.*;
import model.SummonerInfo;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

public class ResponseBuilder {

    private static SendMessage buildSendMessage(long chatId, String text, ReplyKeyboard replyKeyboard) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setParseMode("HTML");
        message.setText(text);
        message.setReplyMarkup(replyKeyboard);
        return message;
    }

    public static SendMessage buildStart(long chatId){
        String text = """
                👋 Добро пожаловать!️
                🌐 По умолчанию выбран сервер EUW. Ты можешь сменить его в меню.
                ℹ️ Прежде, чем воспользоваться основными функциями, введи призывателя 👇""";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildInputInvitation(long chatId) {
        String text = "ℹ️ Введи призывателя в таком формате: <code>ник#тэг</code> 👇";                                  //удалить клавиатуру
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildInputInvitationInstead(long chatId) {
        String text = "❌ Сначала введи призывателя в таком формате: <code>ник#тэг</code> 👇";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildJustMenu(long chatId) {
        String text = "ℹ️ Выбери один из пунктов меню 👇";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildServerSelect(Long chatId) {
        String text = "Выбери сервер 👇";
        return buildSendMessage(chatId, text, KeyboardBuilder.getServerSelectionKeyboard());
    }

    public static SendMessage buildInputApproval(long chatId) {
        String text = "✅ Призыватель найден.";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static EditMessageText buildServerSelectApproval(long chatId, String callbackData, int messageId) {
        EditMessageText message = new EditMessageText();
        message.setChatId(chatId);
        message.setText("✅ Выбран сервер " + callbackData.toUpperCase());
        message.setMessageId(messageId);
        return message;
    }

    public static SendMessage buildProfile(long chatId, SummonerInfo summonerInfo, RankedStatsDto[] rankedStatsDtos, SummonerDto summonerDto) {
        StringBuilder text = new StringBuilder();
        text.append("""
                👤 <b>%s#%s</b>
                ⭐️ <i>%d</i> lvl.
                """.formatted(summonerInfo.gameName(), summonerInfo.tagLine(), summonerDto.summonerLevel));

        StringBuilder ranked = new StringBuilder();
        if (rankedStatsDtos.length == 0) {
            ranked.append("🏆 Unranked");
        }
        else {
            for (RankedStatsDto rsd : rankedStatsDtos) {
                float winrate = (rsd.losses == 0) ? 100 : (float) rsd.wins / ( rsd.wins + rsd.losses) * 100;
                String rankedMode = (rsd.queueType.equals("RANKED_SOLO_5x5")) ? "Ранговая соло/дуо" : "Ранговая FLEX";
                ranked.append("""
                        
                        ======<b>%s</b>=======
                        🏆 %s %s %d lp
                        🟢 Победы: <i>%d</i> 🔴 Поражения: <i>%d</i>
                        📊 Винрейт: <i>%.1f%%</i>
                        """.formatted(rankedMode, rsd.tier, rsd.rank, rsd.leaguePoints, rsd.wins, rsd.losses, winrate));
            }
        }
        text.append(ranked);
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildLiveMatch(long chatId, SummonerInfo summonerInfo, LiveMatchDto liveMatchDto) {
        long currentTime = System.currentTimeMillis();
        long gameDuration = (currentTime - liveMatchDto.gameStartTime) / 1000;
        String gameMode = LeagueDataInterpreter.getGameModeById(liveMatchDto.gameQueueConfigId);

        StringBuilder text = new StringBuilder();
        text.append("""
                👤 <b>%s#%s</b>
                🟢 В игре: %s
                🕝 %s
                """.formatted(summonerInfo.gameName(), summonerInfo.tagLine(), gameMode,
                LeagueDataInterpreter.getGameDuration(gameDuration)));

        for (LiveMatchDto.LiveMatchParticipantDto participant : liveMatchDto.participants) {
            if (participant.puuid.equals(summonerInfo.puuid())) {
                String command = (participant.teamId == 100) ? "🔵 Синяя сторона" : "🔴 Красная сторона";
                String champion = LeagueDataInterpreter.getChampionById(participant.championId);
                String spell1 = LeagueDataInterpreter.getSpellById(participant.spell1Id);
                String spell2 = LeagueDataInterpreter.getSpellById(participant.spell2Id);
                StringBuilder summoner = new StringBuilder();
                summoner.append("""
                        %s
                        ⚜️ Чемпион: %s
                        ▫️ <b>D:</b> %s <b>F:</b> %s
                        """.formatted(command, champion, spell1 , spell2 ));                                               //add runes
                text.append(summoner);
            }
        }
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildLastMatch(long chatId, SummonerInfo summonerInfo, MatchDto matchDto) {
        StringBuilder text = new StringBuilder();
        StringBuilder teams = new StringBuilder();
        teams.append("     🔵 Синяя команда 🔵\n");
        String winLoss = "", profile = "";
        String general = """
                =======================
                🎮 %s
                🕝 %d:%02d
                =======================
                """.formatted(LeagueDataInterpreter.getGameModeById(matchDto.info.queueId),
                matchDto.info.gameDuration / 60, matchDto.info.gameDuration % 60);

        if (matchDto.info.gameMode.equals("CLASSIC")) {
            for (int i = 0; i < 10; i++) {
                MatchDto.ParticipantDto participant = matchDto.info.participants[i];
                int cs = participant.neutralMinionsKilled + participant.totalMinionsKilled;
                if (i == 5){
                    teams.append("     🔴 Красная команда 🔴\n");
                }
                teams.append("""
                        %s: %s — %d/%d/%d | %d cs | %d dmg
                        """.formatted(participant.teamPosition, LeagueDataInterpreter.getChampionById(participant.championId),
                        participant.kills, participant.deaths, participant.assists, cs,
                        participant.totalDamageDealtToChampions
                ));
                if (participant.puuid.equals(summonerInfo.puuid())) {
                    if (participant.win)
                        winLoss = "🟢🟢🟢<b>ПОБЕДА</b>🟢🟢🟢\n\n";
                    else
                        winLoss = "🔴🔴🔴<b>ПОРАЖЕНИЕ</b>🔴🔴🔴\n\n";

                    float kda;
                    if (participant.deaths > 0)
                        kda = (float) (participant.kills + participant.assists) / participant.deaths;
                    else kda = participant.kills + participant.assists;
                    profile = """
                            👤 <b>%s#%s</b>
                            🎭 %s %s (lvl %d)
                            ⚔️ %d/%d/%d (K/DA: %.2f)
                            ⚜️ %d cs
                            ▫️ <b>D:</b> %s <b>F:</b> %s
                            💰 %d золота
                            👀 %d vision score
                            """.formatted(participant.riotIdGameName, participant.riotIdTagline,
                            participant.teamPosition, LeagueDataInterpreter.getChampionById(participant.championId),
                            participant.champLevel, participant.kills, participant.deaths, participant.assists,
                            kda, cs, LeagueDataInterpreter.getSpellById(participant.summoner1Id),
                            LeagueDataInterpreter.getSpellById(participant.summoner2Id),
                            participant.goldEarned, participant.visionScore
                    );
                }
            }

        }
        else {
            for (int i = 0; i < 10; i++) {
                MatchDto.ParticipantDto participant = matchDto.info.participants[i];
                if (i == 5){
                    teams.append("     🔴 Красная команда 🔴\n");
                }
                teams.append("""
                        %s — %d/%d/%d | %d dmg
                        """.formatted(
                        LeagueDataInterpreter.getChampionById(participant.championId), participant.kills, participant.deaths,
                        participant.assists, participant.totalDamageDealtToChampions
                ));
                if (participant.puuid.equals(summonerInfo.puuid())) {
                    if (participant.win)
                        winLoss = "🟢🟢🟢<b>ПОБЕДА</b>🟢🟢🟢\n\n";
                    else
                        winLoss = "🔴🔴🔴<b>ПОРАЖЕНИЕ</b>🔴🔴🔴\n\n";

                    float kda;
                    if (participant.deaths > 0)
                        kda = (float) (participant.kills + participant.assists) / participant.deaths;
                    else kda = participant.kills + participant.assists;
                    profile = """
                            👤 <b>%s#%s</b>
                            🎭 %s (lvl %d)
                            ⚔️ %d/%d/%d (K/DA: %.2f)
                            ▫️ <b>D:</b> %s <b>F:</b> %s
                            💰 %d золота
                            """.formatted(participant.riotIdGameName, participant.riotIdTagline,
                            LeagueDataInterpreter.getChampionById(participant.championId),
                            participant.champLevel, participant.kills, participant.deaths, participant.assists,
                            kda, LeagueDataInterpreter.getSpellById(participant.summoner1Id),
                            LeagueDataInterpreter.getSpellById(participant.summoner2Id), participant.goldEarned
                    );
                }
            }
        }
        text.append(winLoss).append(general).append(profile).append(teams);
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildMatchHistory(long chatId, SummonerInfo summonerInfo, MatchDto[] matchDtos) {
        StringBuilder text = new StringBuilder();
        StringBuilder matches = new StringBuilder();
        float totalWins = 0, totalKills = 0, totalDeaths = 0, totalAssists = 0;
        for (MatchDto matchDto : matchDtos) {
            for (MatchDto.ParticipantDto participant : matchDto.info.participants) {
                if (participant.puuid.equals(summonerInfo.puuid())) {
                    String winLoss = "";
                    if (participant.win) {
                        winLoss = "🟢 ПОБЕДА";
                        totalWins ++;
                    }
                    else winLoss = "🔴 ПОРАЖЕНИЕ";
                    matches.append("""
                            =======================
                            %s: %s %s (%s)
                              %s | %d/%d/%d | %d cs | %d dmg
                            """.formatted(winLoss,
                            LeagueDataInterpreter.getGameModeById(matchDto.info.queueId),
                            LeagueDataInterpreter.getDateByTimestamp(matchDto.info.gameEndTimestamp),
                            LeagueDataInterpreter.getGameDuration(matchDto.info.gameDuration),
                            LeagueDataInterpreter.getChampionById(participant.championId),
                            participant.kills, participant.deaths, participant.assists,
                            participant.totalMinionsKilled + participant.neutralMinionsKilled,
                            participant.totalDamageDealtToChampions
                            ));
                    totalKills += participant.kills;
                    totalDeaths += participant.deaths;
                    totalAssists += participant.assists;
                    break;
                }
            }
        }
        float winrate = totalWins / matchDtos.length * 100;
        float avgKills = totalKills / 10;
        float avgDeaths = totalDeaths / 10;
        float avgAssists = totalAssists / 10;
        String stats = """
                👤 <b>%s#%s</b>
                
                Статистика за последние 10 игр:
                📊 Винрейт: %.1f%%
                ⚔️ K/D/A: %.1f/%.1f/%.1f
                
                """.formatted(summonerInfo.gameName(), summonerInfo.tagLine(), winrate, avgKills, avgDeaths, avgAssists);
        text.append(stats).append(matches);
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildChampMastery(long chatId, SummonerInfo summonerInfo, ChampMasteryDto[] champMasteryDtos) {
        StringBuilder text = new StringBuilder();
        text.append("""
                 👤 <b>%s#%s</b>
                 
                 ⭐️ Топ 10 чемпионов по мастерству:
                 """.formatted(summonerInfo.gameName(), summonerInfo.tagLine()));
        int i = 1;
        for (ChampMasteryDto champMasteryDto : champMasteryDtos) {
            text.append("""
                    %d. %s %d (lvl. %d)
                    """.formatted(i,
                    LeagueDataInterpreter.getChampionById(champMasteryDto.championId),
                    champMasteryDto.championPoints, champMasteryDto.championLevel));
            i++;
        }
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildServerStatus(long chatId, ServerStatusDto serverStatusDto) {
        StringBuilder text = new StringBuilder();
        text.append("🌐 %s\n\n".formatted(serverStatusDto.id));
        if (serverStatusDto.maintenances.length == 0)
            text.append("🟢 Никаких плановых работ не проводится.\n\n");
        else {
            for (ServerStatusDto.StatusDto statusDto : serverStatusDto.maintenances) {
                String title = getRuLocale(statusDto.titles);
                String lastUpdate = (statusDto.updates.length == 0) ? "" : getRuLocale(statusDto.updates[0].translations);
                String updated_at = (statusDto.updates.length == 0) ? "" : statusDto.updates[0].updated_at;
                text.append("""
                        🟡 Запланирована плановая работа:
                            · Заголовок: %s
                            · Статус: %s
                            · Платформы: %s
                            · Последнее обновление (%s): %s
                        """.formatted(
                                    title, statusDto.maintenance_status, String.join(",", statusDto.platforms), updated_at, lastUpdate
                ));
            }
            text.append("\n");
        }
        if (serverStatusDto.incidents.length == 0)
            text.append("🟢 Сервер работает стабильно");
        else {
            for (ServerStatusDto.StatusDto statusDto : serverStatusDto.incidents) {
                String title = getRuLocale(statusDto.titles);
                String updated_at = (statusDto.updates.length == 0) ? "" : statusDto.updates[0].updated_at;
                String lastUpdate = (statusDto.updates.length == 0) ? "" : getRuLocale(statusDto.updates[0].translations);
                text.append("""
                        🔴 Выявлена проблема:
                            · Заголовок: %s
                            · Платформы: %s
                            · Тяжесть: %s
                            · Последнее обновление (%s): %s
                        """.formatted(
                        title, String.join(",", statusDto.platforms), statusDto.incident_severity,
                        updated_at, lastUpdate
                ));
            }
        }
        return buildSendMessage(chatId, text.toString(), KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildBadInputWarning(long chatId) {
        String text = "❌ Неверный формат ввода!";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildEmptyMatchHistoryWarning(long chatId) {
        String text = "ℹ️ К сожалению, история матчей пуста.";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildRiotApiExceptionWarning(long chatId, RiotApiException e) {
        String text = switch (e.getStatusCode()) {
            case 400 -> "❌ 400 Bad Request";
            case 401 -> "❌ 401 Unauthorized";
            case 403 -> "❌ 403 Forbidden";
            case 404 -> "❌ 404 Игрок с такими данными не найден!";
            case 415 -> "❌ 415 Unsupported Media Type";
            case 429 -> "❌ 429 Превышен лимит запросов!";
            case 500 -> "❌ 500 Internal Server Error";
            case 502 -> "❌ 502 Bad Gateway";
            case 503 -> "❌ 503 Service Unavailable";
            case 504 -> "❌ 504 Gateway Timeout";
            default -> null;
        };
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildIoExceptionWarning(long chatId){
        String text = "🔴 Не могу достучаться до серверов Riot. Попробуй позже.";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildInterruptedExceptionWarning(long chatId) {
        String text = "⛔ Соединение было прервано. Попробуй еще раз.";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    public static SendMessage buildPlayerIsOfflineWarning(long chatId) {
        String text = "💤 Призыватель не в игре.";
        return buildSendMessage(chatId, text, KeyboardBuilder.getMainKeyboard());
    }

    private static String getRuLocale(ServerStatusDto.ContentDto[] content) {
        String res = "";
        for (ServerStatusDto.ContentDto contentDto : content) {
            if (contentDto.locale.equals("ru_RU"))
                res = contentDto.content;
        }
        return res;
    }
}
