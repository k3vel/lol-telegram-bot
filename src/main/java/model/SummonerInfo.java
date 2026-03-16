package model;

import java.io.Serializable;

public record SummonerInfo(String puuid, String gameName, String tagLine, String server) implements Serializable {}
