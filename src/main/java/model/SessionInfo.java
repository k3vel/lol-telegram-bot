package model;

import java.io.Serializable;

public record SessionInfo(String puuid, String gameName, String tagLine, String server) implements Serializable {}
