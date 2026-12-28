package io.github.wkeremtech.glidegauge.test;

import io.github.wkeremtech.glidegauge.GlideGauge;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("gamemode survival @p");
            server.runCommand("item replace entity @p armor.chest with elytra[damage=132,enchantments={\"minecraft:unbreaking\":3}]");
            server.runCommand("item replace entity @p weapon.offhand with firework_rocket 12");
            server.runCommand("item replace entity @p hotbar.4 with firework_rocket 20");
            context.waitTicks(10);
            check(context.computeOnClient(mc -> GlideGauge.panel()) == null, "nothing is shown on the ground");
            server.runCommand("tp @p ~ ~120 ~ 0 20");
            context.waitTicks(8);
            context.getInput().holdKeyFor(options -> options.keyJump, 3);
            context.waitFor(mc -> mc.player.isFallFlying());
            context.waitTicks(25);
            GlideGauge.Panel panel = context.computeOnClient(mc -> GlideGauge.panel());
            check(panel != null, "the panel appears in the air");
            check(panel.rockets() == 32, "rockets are counted in both places");
            check(Math.abs(panel.seconds() - 299 * 4) <= 12, "flight time counts Unbreaking: " + panel.seconds());
            check(panel.height() > 60 && panel.height() < 125, "height above ground: " + panel.height());
            check(panel.speed() > 5, "speed: " + panel.speed());
            context.takeScreenshot("gliding");
            context.runOnClient(mc -> mc.player.setXRot(80));
            context.waitFor(mc -> GlideGauge.panel() == null || GlideGauge.panel().pullUp());
            check(context.computeOnClient(mc -> GlideGauge.panel() != null), "warns before the ground, not after");
            context.takeScreenshot("pull-up");
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
