package api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServerStatusDto {
    public String id;
    public String[] locales;
    public StatusDto[] maintenances;
    public StatusDto[] incidents;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StatusDto {
        int id;
        public String created_at;
        public String updated_at;
        public ContentDto[] titles;
        public UpdateDto[] updates;
        public String[] platforms;
        public String maintenance_status;
        public String incident_severity;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ContentDto {
        public String locale;
        public String content;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UpdateDto {
        int id;
        public String created_at;
        public String updated_at;
        public ContentDto[] translations;
    }
}
