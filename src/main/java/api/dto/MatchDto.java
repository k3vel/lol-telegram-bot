package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchDto {
    public InfoDto info;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InfoDto {
        public int gameDuration;
        public long gameEndTimestamp;
        public String gameMode;
        public ParticipantDto[] participants;
        public int queueId;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ParticipantDto {
        public int assists;
        public int baronKills;
        public int champLevel;
        public int championId;
        public int deaths;
        public int dragonKills;
        public boolean gameEndedInSurrender;
        public int goldEarned;
        public int kills;
        public int neutralMinionsKilled;
        public int pentaKills;
        public String puuid;
        public String riotIdGameName;
        public String riotIdTagline;
        public int summoner1Id;
        public int summoner2Id;
        public int teamId;
        public String teamPosition;
        public int totalDamageDealtToChampions;
        public int totalMinionsKilled;
        public int visionScore;
        public boolean win;
    }
}
