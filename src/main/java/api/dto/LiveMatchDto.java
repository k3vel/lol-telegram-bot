package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LiveMatchDto {
    public int gameQueueConfigId;
    public LiveMatchParticipantDto[] participants;
    public LiveMatchChampionDto[] bannedChampions;
    public long gameStartTime;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LiveMatchParticipantDto {
        public String puuid;
        public int teamId;
        public int spell1Id;
        public int spell2Id;
        public int championId;

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LiveMatchChampionDto {
        public int championId;
        public int teamId;
    }
}



