package api;

import api.dto.DDragonChampionListDto;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LeagueDataInterpreter {

    private static final Map<Integer, String> championNames = new HashMap<>();

    public static void initChampions(DDragonChampionListDto champions) {
        for (DDragonChampionListDto.DDragonChampionDto champ : champions.data.values()){
            championNames.put(Integer.parseInt(champ.key), champ.name);
        }
    }

    public static String getGameModeById(int id){
        return switch (id){
            case 400 -> "Обычная (режим выбора)";
            case 420 -> "Ранговая Solo/Duo";
            case 440 -> "Ранговая Flex";
            case 450 -> "Арам";
            case 490 -> "Быстрая игра";
            case 700 -> "Клэш";
            case 720 -> "Клэш Арам";
            case 830,840,850 -> "Против ботов";
            case 900 -> "ARURF";
            case 1400 -> "Книга Абсолютных Умений";
            case 1700 -> "Арена";
            case 2400 -> "Арам Mayhem";
            default -> "Неизвестный режим (" + id + ")";
        };
    }

    public static String getChampionById(int id){
        return championNames.get(id);
    }

    public static String getSpellById(int id){
        return switch (id) {
            case 1 -> "Очищение";
            case 3 -> "Изнурение";
            case 4 -> "Скачок";
            case 6 -> "Призрак";
            case 7 -> "Исцеление";
            case 11 -> "Кара";
            case 12 -> "Телепорт";
            case 13 -> "Ясность";
            case 14 -> "Воспламенение";
            case 21 -> "Барьер";
            case 32 -> "Снежок";
            //maybe for arena
            default -> "Неизвестный спелл (" + id + ")";
        };
    }

    public static String getRegionByServer(String server){
        return switch (server) {
            case "br1", "la1", "la2", "na1" -> "americas";
            case "euw1", "eun1", "ru", "tr1", "me" -> "europe";
            case "kr", "jp1" -> "asia";
            case "oc1", "ph2", "sg2", "th2", "tw2", "vn2" -> "sea";
            default -> "Unknown";
        };
    }

    public static String getDateByTimestamp(long timestamp){
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("Europe/Kyiv"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
        return zdt.format(formatter);
    }

    public static String getGameDuration(long gameDuration){
        long min = gameDuration / 60;
        long sec = gameDuration % 60;
        return "%d:%02d".formatted(min, sec);
    }
}