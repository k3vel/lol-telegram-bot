package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChampMasteryDto {
    public String puuid;
    public int championId;
    public int championLevel;
    public int championPoints;
}
