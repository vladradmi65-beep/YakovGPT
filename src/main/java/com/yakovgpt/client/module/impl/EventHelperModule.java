package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.Set;

public final class EventHelperModule extends Module {
    private static final Set<String> EVENT_MOBS = Set.of(
            "wither", "warden", "ender_dragon", "elder_guardian", "ravager", "evoker"
    );

    private final NumberSetting radius = addSetting(new NumberSetting(
            "Radius", "Detection radius around the player", 24, 8, 64, 2
    ));
    private int lastAlertedEntity = -1;
    private long nextAlertAt;

    public EventHelperModule() {
        super("EventHelper", "Notifies when major PvE event mobs are nearby", Category.PVE);
    }

    @Override
    public void onEnable() {
        lastAlertedEntity = -1;
        nextAlertAt = 0L;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        LivingEntity eventMob = client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(radius.number()),
                entity -> EVENT_MOBS.contains(Registries.ENTITY_TYPE.getId(entity.getType()).getPath())
        ).stream().min((a, b) -> Double.compare(
                client.player.squaredDistanceTo(a), client.player.squaredDistanceTo(b)
        )).orElse(null);

        if (eventMob == null) {
            lastAlertedEntity = -1;
            return;
        }

        long now = System.currentTimeMillis();
        if (eventMob.getId() != lastAlertedEntity && now >= nextAlertAt) {
            String name = eventMob.getDisplayName().getString();
            double distance = Math.sqrt(client.player.squaredDistanceTo(eventMob));
            client.player.sendMessage(Text.literal(
                    "§5[EventHelper] §f" + name + " §7nearby • " + String.format("%.0fm", distance)
            ), false);
            lastAlertedEntity = eventMob.getId();
            nextAlertAt = now + 5000L;
        }
    }
}
