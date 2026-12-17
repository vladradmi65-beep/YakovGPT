package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsCounterModule extends Module {
    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();
    private boolean wasLeftDown;
    private boolean wasRightDown;

    public CpsCounterModule() {
        super("CPS", "Counts left and right mouse clicks per second", Category.HUD);
    }

    @Override
    public void onEnable() {
        leftClicks.clear();
        rightClicks.clear();
        wasLeftDown = false;
        wasRightDown = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null || client.currentScreen != null) return;
        long now = System.currentTimeMillis();
        boolean leftDown = client.options.attackKey.isPressed();
        boolean rightDown = client.options.useKey.isPressed();

        if (leftDown && !wasLeftDown) leftClicks.addLast(now);
        if (rightDown && !wasRightDown) rightClicks.addLast(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        prune(leftClicks, now);
        prune(rightClicks, now);
    }

    public int leftCps() {
        prune(leftClicks, System.currentTimeMillis());
        return leftClicks.size();
    }

    public int rightCps() {
        prune(rightClicks, System.currentTimeMillis());
        return rightClicks.size();
    }

    private static void prune(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }
}
