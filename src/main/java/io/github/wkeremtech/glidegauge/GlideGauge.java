package io.github.wkeremtech.glidegauge;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class GlideGauge implements ClientModInitializer {
    public static final String ID = "glide-gauge";
    private static final int WORN = 60;

    public static final class Settings {
        public boolean warnGround = true;
        public boolean warnWings = true;
    }

    /** What the panel shows; null when not gliding. {@code seconds} is -1 for wings that do not wear. */
    public record Panel(double speed, int height, double climb, int seconds, int life, int rockets, boolean pullUp) {
    }

    private static Settings settings = new Settings();
    private static Panel panel;
    private static boolean warnedWings;
    private static int beep;

    @Override
    public void onInitializeClient() {
        settings = Store.load(Places.config("settings.json"), Settings.class, Settings::new);
        Store.save(Places.config("settings.json"), settings);
        ClientTickEvents.END_CLIENT_TICK.register(GlideGauge::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "panel"), GlideGauge::draw);
    }

    public static Panel panel() {
        return panel;
    }

    private static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !player.isFallFlying()) {
            panel = null;
            warnedWings = false;
            beep = 0;
            return;
        }
        if (mc.isPaused()) return;
        Vec3 move = player.getDeltaMovement();
        int height = height(mc, player);

        int seconds = -1;
        int life = 1;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.has(DataComponents.GLIDER) || !stack.isDamageableItem()) continue;
            int level = EnchantmentHelper.getItemEnchantmentLevel(
                    mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING), stack);
            seconds = Flight.secondsLeft(stack.getMaxDamage(), stack.getDamageValue(), level);
            life = Math.max(1, Flight.secondsLeft(stack.getMaxDamage(), 0, level));
        }
        int rockets = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.FIREWORK_ROCKET)) rockets += stack.getCount();
        }
        boolean pullUp = settings.warnGround && Flight.pullUp(height, move.y, move.length());
        panel = new Panel(move.length() * 20, height, move.y * 20, seconds, life, rockets, pullUp);

        if (pullUp && beep-- <= 0) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), 1.8F, 0.5F));
            beep = 5;
        }
        if (settings.warnWings && !warnedWings && seconds >= 0 && seconds < WORN) {
            warnedWings = true;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.8F, 0.8F));
            player.displayClientMessage(Component.translatable("glide-gauge.worn").withColor(0xFF6A5A), true);
        }
    }

    private static int height(Minecraft mc, LocalPlayer player) {
        Vec3 from = player.position();
        double bottom = mc.level.getMinY();
        // Water is no soft landing at speed, but it does not hurt either; stop at its surface all the same.
        HitResult hit = mc.level.clip(new ClipContext(from, new Vec3(from.x, bottom, from.z), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY, player));
        double ground = hit.getType() == HitResult.Type.MISS ? bottom : hit.getLocation().y;
        return (int) Math.max(0, Math.round(from.y - ground));
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Panel now = panel;
        if (now == null || mc.player == null || mc.options.hideGui) return;
        String climb = now.climb > 1 ? "↑ " : now.climb < -1 ? "↓ " : "→ ";
        Component left = Component.translatable("glide-gauge.speed", Math.round(now.speed));
        Component middle = Component.literal(climb).append(Component.translatable("glide-gauge.up", now.height));
        int gap = 12;
        int wide = mc.font.width(left) + gap + mc.font.width(middle) + gap + 18 + mc.font.width(String.valueOf(now.rockets));
        int x = (g.guiWidth() - wide) / 2;
        int y = g.guiHeight() / 2 + 34;
        g.fill(x - 6, y - 5, x + wide + 6, y + 25, 0x80101418);
        g.drawString(mc.font, left, x, y, 0xFFFFFFFF);
        x += mc.font.width(left) + gap;
        g.drawString(mc.font, middle, x, y, now.pullUp ? 0xFFFF6A5A : 0xFFD6D1EF);
        x += mc.font.width(middle) + gap;
        g.renderItem(new ItemStack(Items.FIREWORK_ROCKET), x, y - 4);
        g.drawString(mc.font, String.valueOf(now.rockets), x + 18, y, now.rockets == 0 ? 0xFFFF6A5A : 0xFFFFFFFF);

        x = (g.guiWidth() - wide) / 2;
        if (now.seconds >= 0) {
            int color = now.seconds < WORN ? 0xFFFF6A5A : 0xFF9D96C4;
            Component wings = Component.translatable("glide-gauge.wings", Flight.clock(now.seconds));
            g.drawString(mc.font, wings, x, y + 13, color);
            int barX = x + mc.font.width(wings) + 6;
            int full = x + wide - barX;
            if (full > 10) {
                g.fill(barX, y + 16, barX + full, y + 18, 0xFF30363C);
                g.fill(barX, y + 16, barX + Math.max(1, full * now.seconds / now.life), y + 18, color);
            }
        }
        if (now.pullUp) {
            g.drawCenteredString(mc.font, Component.translatable("glide-gauge.pull"), g.guiWidth() / 2, g.guiHeight() / 2 - 30, 0xFFFF4A3A);
        }
    }
}
