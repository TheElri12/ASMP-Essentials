package de.theelri12.asmp.main;

import de.theelri12.asmp.fractions.Fraction;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Database {

    private final JavaPlugin plugin;
    private Connection connection;

    public Database(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void connect() throws SQLException {
        plugin.getDataFolder().mkdirs();
        File file = new File(plugin.getDataFolder(), "data.db");
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            plugin.getLogger().warning("Fehler beim Schließen der DB: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS clans (
                    id char(36) PRIMARY KEY,
                    name TEXT,
                    firstcolor TEXT,
                    secondcolor TEXT,
                    fraction TEXT,
                    admin char(36)
                )
            """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid char(36) PRIMARY KEY,
                    clan TEXT,
                    fraction TEXT
                )
            """);
        }
    }

    /*

    PLAYER METHODS

    */

    public UUID getPlayerClan(UUID playerUUID){
        UUID result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT clan FROM players WHERE uuid = ?
            """);
            pstmt.setString(1, playerUUID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String resultValue = rs.getString("clan");
                    result = resultValue == null ? null : UUID.fromString(resultValue);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void setPlayerClan(UUID playerUUID, UUID clanID) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO players (uuid, clan) VALUES (?, ?) " + "ON CONFLICT(uuid) DO UPDATE SET clan = excluded.clan"
            );
            pstmt.setString(1, playerUUID.toString());
            pstmt.setString(2, clanID.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public void removePlayerFromClan(UUID playerUUID) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "UPDATE players SET clan = ? WHERE uuid = ?"
            );
            pstmt.setNull(1, Types.CHAR);
            pstmt.setString(2, playerUUID.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public void setPlayerFraction(UUID playerUUID, Fraction fraction) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO players (uuid, fraction) VALUES (?, ?) " + "ON CONFLICT(uuid) DO UPDATE SET fraction = excluded.fraction"
            );
            pstmt.setString(1, playerUUID.toString());
            pstmt.setString(2, fraction.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Fraction getPlayerFraction(UUID playerUUID) {
        Fraction result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT fraction FROM players WHERE uuid = ?
            """);
            pstmt.setString(1, playerUUID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String fractionString = rs.getString("fraction");
                    if (fractionString != null) {
                        result = Fraction.valueOf(fractionString);
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void removePlayerFromFraction(UUID playerUUID) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "UPDATE players SET fraction = ? WHERE uuid = ?"
            );
            pstmt.setNull(1, Types.LONGVARCHAR);
            pstmt.setString(2, playerUUID.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    /*

    CLAN METHODS

    */

    public String getClanName(UUID clanID) {
        String result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT name FROM clans WHERE id = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result = rs.getString("name");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void setClanName(UUID clanID, String clanName) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO clans (id, name) VALUES (?, ?) " + "ON CONFLICT(id) DO UPDATE SET name = excluded.name"
            );
            pstmt.setString(1, clanID.toString());
            pstmt.setString(2, clanName);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getClanFirstColor(UUID clanID) {
        String result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT firstcolor FROM clans WHERE id = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result = rs.getString("firstcolor");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void setClanFirstColor(UUID clanID, String firstColor) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO clans (id, firstcolor) VALUES (?, ?) " + "ON CONFLICT(id) DO UPDATE SET firstcolor = excluded.firstcolor"
            );
            pstmt.setString(1, clanID.toString());
            pstmt.setString(2, firstColor);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getClanSecondColor(UUID clanID) {
        String result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT secondcolor FROM clans WHERE id = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result = rs.getString("secondcolor");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void setClanSecondColor(UUID clanID, String secondColor) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO clans (id, secondcolor) VALUES (?, ?) " + "ON CONFLICT(id) DO UPDATE SET secondcolor = excluded.secondcolor"
            );
            pstmt.setString(1, clanID.toString());
            pstmt.setString(2, secondColor);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    
    public String getFullClanName(UUID clanID) {
        String firstColor = getClanFirstColor(clanID);
        String secondColor = getClanSecondColor(clanID);
        String clanName = getClanName(clanID);
        if (clanName != null) {
            if (clanName.length() <= 10) { //check if clanName is shorter than or equal to 10
                return  "<b> " + "<gradient:" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names shorter than or equal to 10
            } else if (clanName.length() <= 20) { //check if the clanName is longer than 10
                return  "<b> " + "<gradient:" + firstColor + ":" + secondColor + ":" + firstColor + ":" + secondColor + ">" + "[" + clanName + "]</gradient></b>"; //build the unformatted clan name for names longer than 10
            } else
                return "<red>#!FEHLER!#</red>";
        } else
            return null;
    }

    public void removeClan(UUID clanID) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "DELETE FROM clans WHERE id = ?"
            );
            pstmt.setString(1, clanID.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void setClanFraction(UUID clanID, Fraction fraction) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO clans (id, fraction) VALUES (?, ?) " + "ON CONFLICT(id) DO UPDATE SET fraction = excluded.fraction"
            );
            pstmt.setString(1, clanID.toString());
            pstmt.setString(2, fraction.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Fraction getClanFraction(UUID clanID) {
        Fraction result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT fraction FROM clans WHERE id = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String fractionString = rs.getString("fraction");
                    if (fractionString != null) {
                        result = Fraction.valueOf(fractionString);
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public UUID getClanAdmin(UUID clanID) {
        UUID result = null;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT admin FROM clans WHERE id = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {

                    String resultValue = rs.getString("admin");
                    result = resultValue == null ? null : UUID.fromString(resultValue);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void setClanAdmin(UUID clanID, UUID playerUUID) {
        try {
            PreparedStatement pstmt = connection.prepareStatement(
                    "INSERT INTO clans (id, admin) VALUES (?, ?) " + "ON CONFLICT(id) DO UPDATE SET admin = excluded.admin"
            );
            pstmt.setString(1, clanID.toString());
            pstmt.setString(2, playerUUID.toString());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<UUID> getClanMembers(UUID clanID) {
        List<UUID> result = new ArrayList<>();
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT uuid FROM players WHERE clan = ?
            """);
            pstmt.setString(1, clanID.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    UUID uuid = UUID.fromString(rs.getString("uuid"));
                    result.add(uuid);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public boolean isClanNameTaken(String clanName) {
        boolean result = false;
        try {
            PreparedStatement pstmt = connection.prepareStatement("""
                SELECT name FROM clans WHERE name = ?
            """);
            pstmt.setString(1, clanName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    if (rs.getString("name") != null) {
                        result = true;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

}