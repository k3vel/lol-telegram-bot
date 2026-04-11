package api;

import api.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class RiotDataGetter {
    private final String riotAPIkey;
    private final HttpClient client;
    private final ObjectMapper mapper;

    private static final String ACC_BY_NAME = "https://%s.api.riotgames.com/riot/account/v1/accounts/by-riot-id/%s/%s";
    private static final String MATCH_HISTORY = "https://%s.api.riotgames.com/lol/match/v5/matches/by-puuid/%s/ids?start=0&count=%d";
    private static final String MATCH_BY_ID = "https://%s.api.riotgames.com/lol/match/v5/matches/%s";
    private static final String RANKED_STATS = "https://%s.api.riotgames.com/lol/league/v4/entries/by-puuid/%s";
    private static final String SUMMONER_BY_PUUID = "https://%s.api.riotgames.com/lol/summoner/v4/summoners/by-puuid/%s";
    private static final String LIVE_MATCH = "https://%s.api.riotgames.com/lol/spectator/v5/active-games/by-summoner/%s";
    private static final String CHAMPION_LIST = "https://ddragon.leagueoflegends.com/cdn/%s/data/ru_RU/champion.json";
    private static final String MASTERY = "https://%s.api.riotgames.com/lol/champion-mastery/v4/champion-masteries/by-puuid/%s/top?count=%d";
    private static final String SERVER_STATUS = "https://%s.api.riotgames.com/lol/status/v4/platform-data";
    private static final String PATCHES = "https://ddragon.leagueoflegends.com/api/versions.json";

    public RiotDataGetter(String riotAPIkey, HttpClient client, ObjectMapper mapper) {
        this.riotAPIkey = riotAPIkey;
        this.client = client;
        this.mapper = mapper;
    }

    public AccountDto getAccountByName(String server, String gameName, String tagLine) throws IOException, InterruptedException, RiotApiException {
        String safeGameName = URLEncoder.encode(gameName, StandardCharsets.UTF_8).replace("+", "%20");
        String safeTagLine = URLEncoder.encode(tagLine, StandardCharsets.UTF_8).replace("+", "%20");
        String region = LeagueDataInterpreter.getRegionByServer(server);
        if (region.equals("Unknown"))
            throw new RuntimeException("Unknown region");
        if (region.equals("sea"))
            region = "asia";
        String url = ACC_BY_NAME.formatted(region, safeGameName, safeTagLine);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get puuid. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get puuid");
        }
        return this.mapper.readValue(response.body(), AccountDto.class);
    }

    public String[] getMatchHistory(String server, String puuid, int count) throws IOException, InterruptedException, RiotApiException {
        if (count <= 0 || count > 20) {
            System.err.println("Number of matches must be between 1 and 20");
            throw new IllegalArgumentException("Number of matches must be between 1 and 20");
        }
        String region = LeagueDataInterpreter.getRegionByServer(server);
        if (region.equals("Unknown")) {
            System.err.println("Unknown region");
            throw new IllegalArgumentException("Unknown region");
        }
        String url = MATCH_HISTORY.formatted(region, puuid, count);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get match history. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get match history");
        }
        return this.mapper.readValue(response.body(), String[].class);
    }

    public MatchDto getMatch(String server, String matchId) throws IOException, InterruptedException, RiotApiException {
        String region = LeagueDataInterpreter.getRegionByServer(server);
        if (region.equals("Unknown")) {
            System.err.println("Unknown region");
            throw new IllegalArgumentException("Unknown region");
        }
        String url = MATCH_BY_ID.formatted(region, matchId);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get match. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get the match");
        }
        return this.mapper.readValue(response.body(), MatchDto.class);
    }

    public RankedStatsDto[] getRankedStats(String server, String puuid) throws IOException, InterruptedException, RiotApiException {
        String url = RANKED_STATS.formatted(server, puuid);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get ranked stats. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get ranked stats");
        }
        return this.mapper.readValue(response.body(), RankedStatsDto[].class);
    }

    public SummonerDto getSummoner(String server, String puuid) throws IOException, InterruptedException, RiotApiException {
        String url = SUMMONER_BY_PUUID.formatted(server, puuid);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get summoner. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get summoner");
        }
        return this.mapper.readValue(response.body(), SummonerDto.class);
    }

    public LiveMatchDto getLiveMatch(String server, String puuid) throws IOException, InterruptedException, RiotApiException {
        String url = LIVE_MATCH.formatted(server, puuid);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 404) {
            return null;
        }
        if (response.statusCode() != 200) {
            System.err.println("Failed to get live match. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get live match");
        }
        return this.mapper.readValue(response.body(), LiveMatchDto.class);
    }

    public DDragonChampionListDto getChampionList(String patch) throws IOException, InterruptedException {
        String url = CHAMPION_LIST.formatted(patch);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get champion list. Status: " + response.body());
            throw new RuntimeException("Failed to get champion list");
        }
        return this.mapper.readValue(response.body(), DDragonChampionListDto.class);
    }

    public ChampMasteryDto[] getChampMastery(String server, String puuid, int count) throws IOException, InterruptedException, RiotApiException {
        String url = MASTERY.formatted(server, puuid, count);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get champMastery. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get champMastery");
        }
        return this.mapper.readValue(response.body(), ChampMasteryDto[].class);
    }

    public ServerStatusDto getServerStatus(String server) throws IOException, InterruptedException, RiotApiException {
        String url = SERVER_STATUS.formatted(server);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("X-Riot-Token", this.riotAPIkey).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get server status. Status: " + response.body());
            throw new RiotApiException(response.statusCode(), "Failed to get server status");
        }
        return this.mapper.readValue(response.body(), ServerStatusDto.class);
    }

    public String[] getPatches() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(PATCHES)).build();
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            System.err.println("Failed to get patches. Status: " + response.body());
            throw new RuntimeException("Failed to get patches");
        }
        return this.mapper.readValue(response.body(), String[].class);
    }
}
