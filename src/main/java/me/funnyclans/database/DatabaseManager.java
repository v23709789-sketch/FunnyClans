package me.funnyclans.database;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.lang.reflect.Type;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonDeserializationContext;

public class DatabaseManager {

    private final FunnyClans plugin;
    private Connection connection;
    private final String dbUrl;
    private final Gson gson;
    private final Type playerRanksType;
    private final Type offlineMessagesType;
    private final Type playerPermissionsType;

    private final TableManager tableManager;
    private final ClanSaver clanSaver;
    private final ClanLoader clanLoader;

    public DatabaseManager(FunnyClans plugin) {
        this.plugin = plugin;
        this.dbUrl = "jdbc:sqlite:" + new File(plugin.getDataFolder(), "clans.db").getAbsolutePath();
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Location.class, new LocationAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackAdapter())
                .enableComplexMapKeySerialization()
                .excludeFieldsWithoutExposeAnnotation()
                .create();
        this.playerRanksType = new TypeToken<Map<String, String>>() {}.getType();
        this.offlineMessagesType = new TypeToken<Map<String, List<String>>>() {}.getType();
        this.playerPermissionsType = new TypeToken<Map<String, Map<String, Boolean>>>() {}.getType();

        this.tableManager = new TableManager(plugin, this);
        this.clanSaver = new ClanSaver(plugin, this);
        this.clanLoader = new ClanLoader(plugin, this);
    }

    public void updateClanName(String oldName, ClanData clan) {
        deleteClan(oldName);
        saveClan(clan);
    }

    public void setupDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(dbUrl);

            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA journal_mode=WAL");
                stmt.execute("PRAGMA synchronous=NORMAL");
                stmt.execute("PRAGMA busy_timeout=5000");
            }

            plugin.getLogger().info("Successfully connected to SQLite database.");
            tableManager.createTables();
        } catch (ClassNotFoundException e) {
            plugin.getLogger().log(Level.SEVERE, "SQLite JDBC Driver not found!", e);
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to connect to SQLite database!");
            plugin.getLogger().log(Level.SEVERE, "Failed to connect to SQLite database!", e);
        }
    }

    public void saveClan(ClanData clan) {
        clanSaver.saveClan(clan);
    }

    public List<ClanData> loadClans() {
        return clanLoader.loadClans();
    }

    public void deleteClan(String clanName) {
        String sql = "DELETE FROM clans WHERE clanName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, clanName);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                plugin.getLogger().info("Clan " + clanName + " deleted from database.");
            } else {
                plugin.getLogger().warning("No clan found to delete: " + clanName);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Error deleting clan: " + clanName);
        }
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                plugin.getLogger().info("SQLite connection closed.");
            } catch (SQLException e) {
                plugin.getLogger().severe("Error closing SQLite connection!");
                plugin.getLogger().log(Level.SEVERE, "Error closing SQLite connection!", e);
            }
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public Gson getGson() {
        return gson;
    }

    public Type getPlayerRanksType() {
        return playerRanksType;
    }

    public Type getOfflineMessagesType() {
        return offlineMessagesType;
    }

    public Type getPlayerPermissionsType() {
        return playerPermissionsType;
    }

    private static class LocationAdapter implements JsonSerializer<Location>, JsonDeserializer<Location> {

        @Override
        public JsonElement serialize(Location src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject jsonLocation = new JsonObject();
            jsonLocation.addProperty("world", src.getWorld().getName());
            jsonLocation.addProperty("x", src.getX());
            jsonLocation.addProperty("y", src.getY());
            jsonLocation.addProperty("z", src.getZ());
            jsonLocation.addProperty("yaw", src.getYaw());
            jsonLocation.addProperty("pitch", src.getPitch());
            return jsonLocation;
        }

        @Override
        public Location deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonLocation = json.getAsJsonObject();
            String worldName = jsonLocation.get("world").getAsString();
            World world = Bukkit.getWorld(worldName);

            if (world == null) {
                FunnyClans.getInstance().getLogger().warning("World '" + worldName + "' not found during Location deserialization.");
                throw new JsonParseException("World '" + worldName + "' not found.");
            }

            double x = jsonLocation.get("x").getAsDouble();
            double y = jsonLocation.get("y").getAsDouble();
            double z = jsonLocation.get("z").getAsDouble();
            float yaw = jsonLocation.get("yaw").getAsFloat();
            float pitch = jsonLocation.get("pitch").getAsFloat();

            return new Location(world, x, y, z, yaw, pitch);
        }
    }
}