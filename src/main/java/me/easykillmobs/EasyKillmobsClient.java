package me.easykillmobs;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

import java.util.Comparator;

public class EasyKillmobsClient implements ClientModInitializer {

    public static ModConfig config;

    private static KeyBinding menuKey;
    private static KeyBinding aimKey;
    private static KeyBinding attackKey;
    private static KeyBinding fireworkKey;

    private static int fireworkTimer = 0;

    @Override
    public void onInitializeClient() {

        config = ModConfig.load();

        String category = "EasyKillmobs";

        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.easykillmobs.menu",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_K,
                        category
                )
        );

        aimKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.easykillmobs.aim",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_J,
                        category
                )
        );

        attackKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.easykillmobs.attack",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        category
                )
        );

        fireworkKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.easykillmobs.firework",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_B,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (menuKey.wasPressed()) {
                client.setScreen(new EasyKillScreen());
            }

            while (aimKey.wasPressed()) {
                config.autoAim = !config.autoAim;
                config.save();
                notify(client, "Auto Aim", config.autoAim);
            }

            while (attackKey.wasPressed()) {
                config.autoAttack = !config.autoAttack;
                config.save();
                notify(client, "Auto Attack", config.autoAttack);
            }

            while (fireworkKey.wasPressed()) {
                config.autoFirework = !config.autoFirework;
                config.save();
                notify(client, "Auto Firework", config.autoFirework);
            }

            if (client.player == null || client.world == null) {
                return;
            }

            LivingEntity target = findTarget(client);

            if (target != null && config.autoAim) {
                aimAt(client, target);
            }

            if (target != null && config.autoAttack) {
                attack(client, target);
            }

            if (config.autoFirework) {
                handleFirework(client);
            }
        });
    }

    private static void notify(
            MinecraftClient client,
            String feature,
            boolean enabled
    ) {
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal(
                            "§6[EasyKillmobs] §f" + feature +
                            ": " + (enabled ? "§aON" : "§cOFF")
                    ),
                    true
            );
        }
    }

    private static LivingEntity findTarget(MinecraftClient client) {

        if (client.player == null || client.world == null) {
            return null;
        }

        PlayerEntity player = client.player;

        String name = config.targetName.trim();

        return client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(config.aimRange),
                entity -> {

                    if (entity == player || !entity.isAlive()) {
                        return false;
                    }

                    if (entity instanceof PlayerEntity) {
                        if (!config.targetPlayers) {
                            return false;
                        }
                    } else if (!config.targetMobs) {
                        return false;
                    }

                    if (!name.isEmpty()) {
                        return entity.getName().getString()
                                .equalsIgnoreCase(name);
                    }

                    if (entity instanceof MobEntity mob) {
                        return mob.getTarget() == player;
                    }

                    return false;
                }
        ).stream()

                .min(Comparator.comparingDouble(entity -> {

                    if (name.isEmpty()
                            && entity instanceof MobEntity mob) {
                        return mob.getHealth();
                    }

                    return entity.squaredDistanceTo(player);
                }))

                .orElse(null);
    }

    private static void aimAt(
            MinecraftClient client,
            LivingEntity target
    ) {

        PlayerEntity player = client.player;

        if (player == null || !target.isAlive()) {
            return;
        }

        Vec3d eyes = player.getCameraPosVec(1.0F);

        Vec3d destination =
                target.getBoundingBox().getCenter();

        double dx = destination.x - eyes.x;
        double dy = destination.y - eyes.y;
        double dz = destination.z - eyes.z;

        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (
                Math.toDegrees(Math.atan2(dz, dx)) - 90.0
        );

        float pitch = (float) (
                -Math.toDegrees(Math.atan2(dy, horizontal))
        );

        player.setYaw(yaw);
        player.setPitch(pitch);
    }

    private static void attack(
            MinecraftClient client,
            LivingEntity target
    ) {

        PlayerEntity player = client.player;

        if (player == null || client.interactionManager == null) {
            return;
        }

        if (!target.isAlive()) {
            return;
        }

        if (player.squaredDistanceTo(target)
                > config.attackRange * config.attackRange) {
            return;
        }

        if (!player.canSee(target)) {
            return;
        }

        if (player.getAttackCooldownProgress(0.0F) < 1.0F) {
            return;
        }

        client.interactionManager.attackEntity(player, target);

        player.swingHand(Hand.MAIN_HAND);
    }

    private static void handleFirework(
            MinecraftClient client
    ) {

        PlayerEntity player = client.player;

        if (player == null || client.interactionManager == null) {
            return;
        }

        // Elytra only
        if (!player.isFallFlying()) {
            fireworkTimer = 0;
            return;
        }

        fireworkTimer++;

        if (fireworkTimer < config.fireworkInterval) {
            return;
        }

        fireworkTimer = 0;

        int oldSlot = player.getInventory().selectedSlot;

        for (int i = 0; i < 36; i++) {

            if (!player.getInventory().getStack(i)
                    .isOf(Items.FIREWORK_ROCKET)) {
                continue;
            }

            if (i < 9) {

                player.getInventory().selectedSlot = i;

                client.interactionManager.interactItem(
                        player,
                        Hand.MAIN_HAND
                );

                player.getInventory().selectedSlot = oldSlot;

            } else {

                int syncId =
                        player.currentScreenHandler.syncId;

                client.interactionManager.clickSlot(
                        syncId,
                        i,
                        oldSlot,
                        SlotActionType.SWAP,
                        player
                );

                client.interactionManager.interactItem(
                        player,
                        Hand.MAIN_HAND
                );

                client.interactionManager.clickSlot(
                        syncId,
                        i,
                        oldSlot,
                        SlotActionType.SWAP,
                        player
                );
            }

            return;
        }
    }
}
