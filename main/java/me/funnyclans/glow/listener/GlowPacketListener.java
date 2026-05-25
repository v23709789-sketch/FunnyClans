package me.funnyclans.glow.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import me.funnyclans.FunnyClans;
import me.funnyclans.glow.GlowManager;
import me.funnyclans.glow.cache.EntityCache;
import me.funnyclans.glow.cache.ColorCache;
import me.funnyclans.glow.armor.ArmorPacketSender;
import me.funnyclans.glow.packet.*;

public class GlowPacketListener extends PacketListenerAbstract {
    private final FunnyClans plugin;
    private final GlowManager glowManager;
    public final EntityCache entityCache;
    public final ColorCache colorCache;
    public final ArmorPacketSender packetSender;
    private final EquipmentPacketHandler equipmentHandler;
    private final SpawnPlayerPacketHandler spawnHandler;
    private final EntityMetadataPacketHandler metadataHandler;

    public GlowPacketListener(FunnyClans plugin, GlowManager glowManager) {
        super(PacketListenerPriority.HIGH);
        this.plugin = plugin;
        this.glowManager = glowManager;
        this.entityCache = glowManager.getEntityCache();
        this.colorCache = glowManager.getColorCache();
        this.packetSender = new ArmorPacketSender(plugin);
        this.equipmentHandler = new EquipmentPacketHandler(plugin, glowManager, entityCache, colorCache);
        this.spawnHandler = new SpawnPlayerPacketHandler(plugin, glowManager, entityCache);
        this.metadataHandler = new EntityMetadataPacketHandler(plugin, glowManager, entityCache, colorCache);
    }

    public void register() {
        if (PacketEvents.getAPI() != null) {
            PacketEvents.getAPI().getEventManager().registerListener(this);
            plugin.getLogger().info("GlowPacketListener registered.");
        } else {
            plugin.getLogger().warning("PacketEvents API not found. Glow features disabled.");
        }
    }

    public void unregister() {
        if (PacketEvents.getAPI() != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(this);
        }
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (!glowManager.isEnabled()) return;

        PacketTypeCommon packetType = event.getPacketType();

        try {
            if (packetType.equals(PacketType.Play.Server.ENTITY_EQUIPMENT)) {
                equipmentHandler.handle(event);
            } else if (packetType.equals(PacketType.Play.Server.SPAWN_PLAYER)) {
                spawnHandler.handle(event);
            } else if (packetType.equals(PacketType.Play.Server.ENTITY_METADATA)) {
                metadataHandler.handle(event);
            }
        } catch (Exception e) {
            if (glowManager.isEnabled()) {
            }
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
    }
}