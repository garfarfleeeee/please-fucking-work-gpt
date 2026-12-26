package gg.garf.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import org.lwjgl.glfw.GLFW;

public class GarfVisualsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    static boolean visualsEnabled = true;
    static boolean ambientEnabled = true;
    static boolean sprintTrailEnabled = true;
    static boolean hurtBurstEnabled = true;

    private int ambientCooldown = 0;
    private int hurtCooldown = 0;
    private float previousHealth = -1.0f;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.garfvisuals.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GarfVisualsScreen());
                } else if (client.currentScreen instanceof GarfVisualsScreen) {
                    client.setScreen(null);
                }
            }
            tickEffects(client);
        });
    }

    private void tickEffects(MinecraftClient client) {
        if (!visualsEnabled || client.player == null || client.world == null) return;

        if (ambientEnabled && --ambientCooldown <= 0) {
            ambientCooldown = 5;
            var p = client.player;
            Random random = client.world.random;
            double x = p.getX() + (random.nextDouble() - 0.5) * 1.8;
            double y = p.getY() + random.nextDouble() * 1.8;
            double z = p.getZ() + (random.nextDouble() - 0.5) * 1.8;
            client.world.addParticle(ParticleTypes.WHITE_ASH, false, false, x, y, z, 0, 0.015, 0);
        }

        if (sprintTrailEnabled && client.player.isSprinting() && client.player.age % 3 == 0) {
            var p = client.player;
            client.world.addParticle(ParticleTypes.SNOWFLAKE, false, false,
                    p.getX(), p.getY() + 0.15, p.getZ(),
                    0, 0.025, 0);
        }

        float health = client.player.getHealth();
        if (previousHealth >= 0 && health < previousHealth && hurtBurstEnabled && hurtCooldown <= 0) {
            hurtCooldown = 12;
            var p = client.player;
            for (int i = 0; i < 8; i++) {
                double vx = (client.world.random.nextDouble() - 0.5) * 0.18;
                double vz = (client.world.random.nextDouble() - 0.5) * 0.18;
                client.world.addParticle(ParticleTypes.SMOKE, false, false,
                        p.getX(), p.getY() + 0.9, p.getZ(), vx, 0.04, vz);
            }
        }
        previousHealth = health;
        if (hurtCooldown > 0) hurtCooldown--;
    }
}
