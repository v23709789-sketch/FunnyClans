package me.funnyclans.glow.cache;

import me.funnyclans.data.ClanData;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EntityCache {
    private final Map<Integer, UUID> entityIdToPlayerId = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> playerIdToEntityId = new ConcurrentHashMap<>();

    public void put(int entityId, UUID playerId) {
        entityIdToPlayerId.put(entityId, playerId);
        playerIdToEntityId.put(playerId, entityId);
    }

    public UUID getPlayerId(int entityId) {
        return entityIdToPlayerId.get(entityId);
    }

    public Integer getEntityId(UUID playerId) {
        return playerIdToEntityId.get(playerId);
    }

    public void removeEntity(int entityId) {
        UUID playerId = entityIdToPlayerId.remove(entityId);
        if (playerId != null) {
            playerIdToEntityId.remove(playerId);
        }
    }

    public void removePlayer(UUID playerId) {
        Integer entityId = playerIdToEntityId.remove(playerId);
        if (entityId != null) {
            entityIdToPlayerId.remove(entityId);
        }
    }

    public void clearForClan(ClanData clan) {
        for (String memberId : clan.getMemberIds()) {
            try {
                UUID memberUUID = UUID.fromString(memberId);
                removePlayer(memberUUID);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void clear() {
        entityIdToPlayerId.clear();
        playerIdToEntityId.clear();
    }
}