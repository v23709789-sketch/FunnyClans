package me.funnyclans.config;

import java.util.HashMap;
import java.util.Map;

public class ClanRankConfig {

    public String name;
    public String displayName;
    public int priority;
    public Map<String, Boolean> permissions;

    public ClanRankConfig(String name, String displayName, int priority, Map<String, Boolean> permissions) {
        this.name = name;
        this.displayName = displayName;
        this.priority = priority;
        this.permissions = (permissions != null) ? new HashMap<>(permissions) : new HashMap<>();
    }

    public String getName() {
        return name;
    }


    public boolean hasPermission(String permission) {
        return permissions.getOrDefault(permission, false);
    }

}