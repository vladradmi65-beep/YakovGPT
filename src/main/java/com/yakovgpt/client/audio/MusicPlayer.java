package com.yakovgpt.client.audio;

import com.yakovgpt.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class MusicPlayer {
    private static final Identifier SOUND_EVENT = Identifier.of("yakovgpt", "music.loop");
    private static final Identifier TRACK_FILE = Identifier.of("yakovgpt", "sounds/music/track.ogg");
    private static PositionedSoundInstance current;
    private static boolean warnedMissing;

    private MusicPlayer() {}

    public static void tick(MinecraftClient client) {
        boolean enabled = ModuleManager.isEnabled("Music");
        if (!enabled || client.player == null || client.world == null) {
            stop(client);
            warnedMissing = false;
            return;
        }

        if (client.getResourceManager().getResource(TRACK_FILE).isEmpty()) {
            stop(client);
            if (!warnedMissing) {
                client.player.sendMessage(Text.literal(
                        "YGPT Music: add your OGG file as assets/yakovgpt/sounds/music/track.ogg"),
                        false);
                warnedMissing = true;
            }
            return;
        }

        if (client.getSoundManager().get(SOUND_EVENT) == null) {
            stop(client);
            if (!warnedMissing) {
                client.player.sendMessage(Text.literal(
                        "YGPT Music: sound event not loaded. Reload resources with F3+T."),
                        false);
                warnedMissing = true;
            }
            return;
        }

        warnedMissing = false;
        if (current == null || !client.getSoundManager().isPlaying(current)) {
            current = new PositionedSoundInstance(
                    SOUND_EVENT,
                    SoundCategory.MUSIC,
                    0.70F,
                    1.0F,
                    Random.create(),
                    true,
                    0,
                    SoundInstance.AttenuationType.NONE,
                    0.0,
                    0.0,
                    0.0,
                    true
            );
            client.getSoundManager().play(current);
        }
    }

    public static void stop(MinecraftClient client) {
        if (current != null) {
            client.getSoundManager().stop(current);
            current = null;
        }
    }
}
