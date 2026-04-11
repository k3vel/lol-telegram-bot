package db;

import model.SessionInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class DatabaseManager {
    private Connection connection;
    private static DatabaseManager instance;
    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class.getName());

    private DatabaseManager() throws ClassNotFoundException, SQLException {
        String server = "localhost:5432";
        String database = "statbotsessions";
        Class.forName("org.postgresql.Driver");
        String connectionString = "jdbc:postgresql://"+server+"/"+database;
        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");
        connection = DriverManager.getConnection(connectionString, username, password);
        log.info("Connected to PostgreSQL successfully! (database: {})", database);
    }

    public static DatabaseManager getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                log.info("Connection closed successfully!");
            } catch (SQLException e) {
                log.error("Error while closing connection", e);
            }
        }
    }

    public SessionInfo getSession(long chatId) {
        String query = "SELECT * FROM sessions WHERE chatid=?";
        try (PreparedStatement prstatement = connection.prepareStatement(query)){
            prstatement.setLong(1, chatId);
            ResultSet resultSet = prstatement.executeQuery();
            if (resultSet.next()) {
                String puuid = resultSet.getString("puuid");
                String gameName = resultSet.getString("game_name");
                String tagLine = resultSet.getString("tag_line");
                String server = resultSet.getString("server");
                resultSet.close();
                return new SessionInfo(puuid, gameName, tagLine, server);
            }
            resultSet.close();
            return null;
        }
        catch (SQLException e) {
            log.error("Error while getting session", e);
            throw new RuntimeException(e);
        }
    }

    public boolean addSession(long chatId, SessionInfo session) {
        String query = "INSERT INTO sessions VALUES(?,?,?,?,?)";
        try (PreparedStatement prstatement = connection.prepareStatement(query)){
            prstatement.setLong(1, chatId);
            prstatement.setString(2, session.puuid());
            prstatement.setString(3, session.gameName());
            prstatement.setString(4, session.tagLine());
            prstatement.setString(5, session.server());
            return prstatement.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error while adding session", e);
            throw new RuntimeException(e);
        }
    }

    public boolean updateSummoner(long chatId, String puuid, String gameName, String tagLine) {
        String query = """
                    UPDATE sessions
                    SET puuid=?, game_name=?, tag_line=?
                    WHERE chatid=?""";
        try (PreparedStatement prstatement = connection.prepareStatement(query)){
            prstatement.setString(1, puuid);
            prstatement.setString(2, gameName);
            prstatement.setString(3, tagLine);
            prstatement.setLong(4, chatId);
            return prstatement.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error while updating summoner", e);
            throw new RuntimeException(e);
        }
    }

    public boolean updateServer(long chatId, String server) {
        String query = "UPDATE sessions SET server=? WHERE chatid=?";
        try (PreparedStatement prstatement = connection.prepareStatement(query)){
            prstatement.setString(1, server);
            prstatement.setLong(2, chatId);
            return prstatement.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Error while updating server", e);
            throw new RuntimeException(e);
        }
    }
}
