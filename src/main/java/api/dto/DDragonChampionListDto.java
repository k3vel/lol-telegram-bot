package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DDragonChampionListDto {
    public String version;
    public Map<String, DDragonChampionDto> data;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DDragonChampionDto {
        public String id;
        public String name;
        public String key;
    }
}
