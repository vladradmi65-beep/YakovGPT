package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.BooleanSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import com.yakovgpt.client.module.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AutoInvizkaModule extends Module {
    private static final Pattern PRICE_PATTERN = Pattern.compile(
            "(?iu)(?:цена|стоимость|price|cost)\\D{0,18}([0-9][0-9\\s.,]*)"
    );

    private final NumberSetting refreshAt = addSetting(new NumberSetting(
            "Refresh At", "Refresh invisibility below this many seconds", 12, 3, 45, 1
    ));
    private final NumberSetting cooldown = addSetting(new NumberSetting(
            "Cooldown", "Seconds between auction searches", 30, 10, 180, 5
    ));
    private final NumberSetting maxPrice = addSetting(new NumberSetting(
            "Max Price", "Never click a listing above this price", 250000, 1, 1000000000, 1000
    ));
    private final StringSetting searchName = addSetting(new StringSetting(
            "Search Name", "Auction search text", "Зелье невидимости"
    ));
    private final BooleanSetting autoBuy = addSetting(new BooleanSetting(
            "Auto Buy", "Click the cheapest clearly-priced matching listing", true
    ));

    private enum State {
        IDLE, WAITING_FOR_RESULTS, WAITING_FOR_CONFIRM
    }

    private State state = State.IDLE;
    private long phaseStartedAt;
    private long nextSearchAt;
    private int clickedSyncId = -1;
    private boolean potionUseActive;
    private boolean sawUseAnimation;
    private int potionUseTicks;
    private int previousSlot = -1;
    private int swappedInventorySlot = -1;

    public AutoInvizkaModule() {
        super("AutoInvizka", "Finds and buys the cheapest visible invisibility potion listing", Category.PVE);
    }

    @Override
    public void onDisable() {
        restoreSelectedSlot();
        state = State.IDLE;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.player.networkHandler == null) return;

        long now = System.currentTimeMillis();
        if (potionUseActive) {
            tickPotionUse(client, now);
            return;
        }

        if (state == State.WAITING_FOR_CONFIRM) {
            tickConfirmation(client, now);
            return;
        }

        if (state == State.WAITING_FOR_RESULTS) {
            tickAuctionResults(client, now);
            return;
        }

        StatusEffectInstance invisibility = client.player.getStatusEffect(StatusEffects.INVISIBILITY);
        if (invisibility != null && (invisibility.isInfinite()
                || invisibility.getDuration() > refreshAt.number() * 20.0)) return;

        if (client.currentScreen != null || now < nextSearchAt || client.player.isUsingItem()) return;

        int potionSlot = findPotionSlot(client);
        if (potionSlot >= 0) {
            beginPotionUse(client, potionSlot);
            return;
        }

        String query = searchName.value().trim();
        if (query.isEmpty()) return;

        client.player.networkHandler.sendChatCommand("ah search " + query);
        state = State.WAITING_FOR_RESULTS;
        phaseStartedAt = now;
    }

    private void tickAuctionResults(MinecraftClient client, long now) {
        if (!(client.currentScreen instanceof HandledScreen<?>)) {
            if (now - phaseStartedAt > 12000L) {
                state = State.IDLE;
                nextSearchAt = now + (long) (cooldown.number() * 1000.0);
            }
            return;
        }

        ScreenHandler handler = client.player.currentScreenHandler;
        Candidate candidate = findCheapestListing(handler);
        if (candidate == null) {
            if (now - phaseStartedAt > 8000L) {
                client.player.sendMessage(net.minecraft.text.Text.literal(
                        "§6[AutoInvizka] §eNo matching listing with a readable price was found."
                ), false);
                state = State.IDLE;
                nextSearchAt = now + (long) (cooldown.number() * 1000.0);
            }
            return;
        }

        if (candidate.price > Math.round(maxPrice.number())) {
            client.player.sendMessage(net.minecraft.text.Text.literal(
                    "§6[AutoInvizka] §eCheapest listing is over Max Price: " + candidate.price
            ), false);
            state = State.IDLE;
            nextSearchAt = now + (long) (cooldown.number() * 1000.0);
            return;
        }

        if (!autoBuy.enabled()) {
            client.player.sendMessage(net.minecraft.text.Text.literal(
                    "§6[AutoInvizka] §aCheapest visible listing: " + candidate.price
            ), false);
            state = State.IDLE;
            nextSearchAt = now + (long) (cooldown.number() * 1000.0);
            return;
        }

        // Click only a matching potion listing whose lore exposes a parsable price.
        client.interactionManager.clickSlot(
                handler.syncId, candidate.slot, 0, SlotActionType.PICKUP, client.player
        );
        clickedSyncId = handler.syncId;
        phaseStartedAt = now;
        state = State.WAITING_FOR_CONFIRM;
    }

    private void tickConfirmation(MinecraftClient client, long now) {
        if (!(client.currentScreen instanceof HandledScreen<?>)) {
            finishAuctionAttempt(now);
            return;
        }

        ScreenHandler handler = client.player.currentScreenHandler;
        String title = client.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT);
        if (handler.syncId != clickedSyncId && isConfirmationTitle(title)) {
            int confirmSlot = findConfirmationButton(handler);
            if (confirmSlot >= 0) {
                client.interactionManager.clickSlot(
                        handler.syncId, confirmSlot, 0, SlotActionType.PICKUP, client.player
                );
                finishAuctionAttempt(now);
                return;
            }
        }

        // Never keep clicking an unfamiliar menu. It may need a server-specific confirmation action.
        if (now - phaseStartedAt > 4000L) finishAuctionAttempt(now);
    }

    private Candidate findCheapestListing(ScreenHandler handler) {
        int containerSlots = Math.max(0, handler.slots.size() - 36);
        Candidate best = null;

        for (int slotId = 0; slotId < containerSlots; slotId++) {
            ItemStack stack = handler.slots.get(slotId).getStack();
            if (stack.isEmpty() || !isInvisibilityPotion(stack)) continue;

            long price = readPrice(stack);
            if (price < 0L) continue;

            if (best == null || price < best.price) {
                best = new Candidate(slotId, price);
            }
        }
        return best;
    }

    private int findConfirmationButton(ScreenHandler handler) {
        int containerSlots = Math.max(0, handler.slots.size() - 36);
        for (int slotId = 0; slotId < containerSlots; slotId++) {
            String name = handler.slots.get(slotId).getStack().getName()
                    .getString().toLowerCase(Locale.ROOT);
            if (name.contains("подтверд") || name.contains("купить")
                    || name.contains("confirm") || name.contains("buy")) {
                return slotId;
            }
        }
        return -1;
    }

    private boolean isConfirmationTitle(String title) {
        return title.contains("подтверж") || title.contains("покуп")
                || title.contains("confirm") || title.contains("purchase");
    }

    private long readPrice(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return -1L;

        for (var line : lore.lines()) {
            Matcher matcher = PRICE_PATTERN.matcher(line.getString());
            if (!matcher.find()) continue;

            String digits = matcher.group(1).replaceAll("[^0-9]", "");
            if (digits.isEmpty()) continue;
            try {
                return Long.parseLong(digits);
            } catch (NumberFormatException ignored) {
                return -1L;
            }
        }
        return -1L;
    }

    private boolean isInvisibilityPotion(ItemStack stack) {
        String name = stack.getName().getString().toLowerCase(Locale.ROOT);
        if (name.contains("невид") || name.contains("invis")) return true;

        if (!stack.isOf(Items.POTION)) return false;
        var contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;

        return contents.potion().filter(potion ->
                potion.equals(Potions.INVISIBILITY) || potion.equals(Potions.LONG_INVISIBILITY)
        ).isPresent();
    }

    private int findPotionSlot(MinecraftClient client) {
        for (int slot = 0; slot < 36; slot++) {
            if (isInvisibilityPotion(client.player.getInventory().getStack(slot))) return slot;
        }
        return -1;
    }

    private void beginPotionUse(MinecraftClient client, int inventorySlot) {
        var inventory = client.player.getInventory();
        previousSlot = inventory.selectedSlot;
        swappedInventorySlot = -1;

        if (inventorySlot >= 9) {
            client.interactionManager.clickSlot(
                    client.player.currentScreenHandler.syncId,
                    inventorySlot,
                    previousSlot,
                    SlotActionType.SWAP,
                    client.player
            );
            swappedInventorySlot = inventorySlot;
        } else {
            inventory.setSelectedSlot(inventorySlot);
        }

        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        potionUseActive = true;
        sawUseAnimation = false;
        potionUseTicks = 0;
    }

    private void tickPotionUse(MinecraftClient client, long now) {
        potionUseTicks++;
        if (client.player.isUsingItem()) {
            sawUseAnimation = true;
        } else if (sawUseAnimation || potionUseTicks > 4) {
            restoreSelectedSlot();
            nextSearchAt = now + (long) (cooldown.number() * 1000.0);
        }
    }

    private void restoreSelectedSlot() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && previousSlot >= 0 && previousSlot < 9) {
            if (swappedInventorySlot >= 9 && swappedInventorySlot < 36
                    && client.interactionManager != null) {
                client.interactionManager.clickSlot(
                        client.player.currentScreenHandler.syncId,
                        swappedInventorySlot,
                        previousSlot,
                        SlotActionType.SWAP,
                        client.player
                );
            } else if (client.player.getInventory().selectedSlot != previousSlot
                    && client.player.getInventory().selectedSlot < 9) {
                client.player.getInventory().setSelectedSlot(previousSlot);
            }
        }

        potionUseActive = false;
        sawUseAnimation = false;
        potionUseTicks = 0;
        previousSlot = -1;
        swappedInventorySlot = -1;
    }

    private void finishAuctionAttempt(long now) {
        state = State.IDLE;
        clickedSyncId = -1;
        nextSearchAt = now + (long) (cooldown.number() * 1000.0);
    }

    private record Candidate(int slot, long price) {}
}
