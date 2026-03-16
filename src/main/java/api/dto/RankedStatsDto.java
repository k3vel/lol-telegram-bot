package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RankedStatsDto {
    public String queueType;
    public String tier;
    public String rank;
    public int leaguePoints;
    public int wins;
    public int losses;
    public boolean inactive;
    public boolean hotStreak;
}
