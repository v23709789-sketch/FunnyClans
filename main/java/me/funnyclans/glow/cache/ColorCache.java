package me.funnyclans.glow.cache;

import me.funnyclans.data.ClanData;
import org.bukkit.Color;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ColorCache {
    private final Map<UUID, Map<UUID, Color>> viewerTargetCache = new ConcurrentHashMap<>();

    public void put(UUID viewerId, UUID targetId, Color color) {
        viewerTargetCache.computeIfAbsent(viewerId, k -> new ConcurrentHashMap<>())
                .put(targetId, color);
    }

    public Color get(UUID viewerId, UUID targetId) {
        Map<UUID, Color> viewerCache = viewerTargetCache.get(viewerId);
        return viewerCache != null ? viewerCache.get(targetId) : null;
    }

    public void removeForViewer(UUID viewerId) {
        viewerTargetCache.remove(viewerId);
    }

    public void removeForTarget(UUID targetId) {
        for (Map<UUID, Color> cache : viewerTargetCache.values()) {
            cache.remove(targetId);
        }
    }

    public void clearForPlayer(UUID playerId) {
        viewerTargetCache.remove(playerId);
        removeForTarget(playerId);
    }

    public void clearForClan(ClanData clan) {
        for (String memberId : clan.getMemberIds()) {
            try {
                UUID memberUUID = UUID.fromString(memberId);
                clearForPlayer(memberUUID);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void clear() {
        viewerTargetCache.clear();
    }
}