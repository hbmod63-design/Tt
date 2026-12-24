
package me.easykillmobs;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class EasyKillScreen extends Screen {

    private TextFieldWidget targetField;

    public EasyKillScreen() {
        super(Text.literal("EasyKillmobs"));
    }

    @Override
    protected void init() {

        int center = width / 2;
        int y = 45;

        // Auto Aim
        addDrawableChild(
                ButtonWidget.builder(
                        toggleText("Auto Aim",
                                EasyKillmobsClient.config.autoAim),
                        button -> {
                            EasyKillmobsClient.config.autoAim =
                                    !EasyKillmobsClient.config.autoAim;

                            button.setMessage(
                                    toggleText("Auto Aim",
                                            EasyKillmobsClient.config.autoAim)
                            );

                            EasyKillmobsClient.config.save();
                        }
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 27;

        // Auto Attack
        addDrawableChild(
                ButtonWidget.builder(
                        toggleText("Auto Attack",
                                EasyKillmobsClient.config.autoAttack),
                        button -> {
                            EasyKillmobsClient.config.autoAttack =
                                    !EasyKillmobsClient.config.autoAttack;

                            button.setMessage(
                                    toggleText("Auto Attack",
                                            EasyKillmobsClient.config.autoAttack)
                            );

                            EasyKillmobsClient.config.save();
                        }
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 27;

        // Auto Firework
        addDrawableChild(
                ButtonWidget.builder(
                        toggleText("Auto Firework",
                                EasyKillmobsClient.config.autoFirework),
                        button -> {
                            EasyKillmobsClient.config.autoFirework =
                                    !EasyKillmobsClient.config.autoFirework;

                            button.setMessage(
                                    toggleText("Auto Firework",
                                            EasyKillmobsClient.config.autoFirework)
                            );

                            EasyKillmobsClient.config.save();
                        }
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 35;

        // Target name
        targetField = new TextFieldWidget(
                textRenderer,
                center - 100,
                y,
                200,
                20,
                Text.literal("Target")
        );

        targetField.setMaxLength(32);

        targetField.setText(
                EasyKillmobsClient.config.targetName
        );

        targetField.setPlaceholder(
                Text.literal("Player or Mob name")
        );

        addDrawableChild(targetField);

        y += 30;

        // Target Players
        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Target Players: " +
                                (EasyKillmobsClient.config.targetPlayers
                                        ? "ON" : "OFF")),
                        button -> {
                            EasyKillmobsClient.config.targetPlayers =
                                    !EasyKillmobsClient.config.targetPlayers;

                            button.setMessage(
                                    Text.literal("Target Players: " +
                                            (EasyKillmobsClient.config.targetPlayers
                                                    ? "ON" : "OFF"))
                            );

                            EasyKillmobsClient.config.save();
                        }
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 25;

        // Target Mobs
        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Target Mobs: " +
                                (EasyKillmobsClient.config.targetMobs
                                        ? "ON" : "OFF")),
                        button -> {
                            EasyKillmobsClient.config.targetMobs =
                                    !EasyKillmobsClient.config.targetMobs;

                            button.setMessage(
                                    Text.literal("Target Mobs: " +
                                            (EasyKillmobsClient.config.targetMobs
                                                    ? "ON" : "OFF"))
                            );

                            EasyKillmobsClient.config.save();
                        }
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 30;

        // Save Settings
        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Save Settings"),
                        button -> saveSettings()
                ).dimensions(center - 100, y, 200, 20).build()
        );

        y += 27;

        // Close
        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Close"),
                        button -> close()
                ).dimensions(center - 100, y, 200, 20).build()
        );
    }

    private Text toggleText(String name, boolean enabled) {
        return Text.literal(
                name + ": " + (enabled ? "ON" : "OFF")
        );
    }

    private void saveSettings() {
        EasyKillmobsClient.config.targetName =
                targetField.getText().trim();

        EasyKillmobsClient.config.save();
    }

    @Override
    public void close() {
        saveSettings();
        super.close();
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {

        // Fixed for Minecraft 1.20.1
        renderBackground(context);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("EasyKillmobs"),
                width / 2,
                20,
                0xFFD83B
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("Target name (empty = chasing mobs)"),
                width / 2,
                targetField.getY() - 12,
                0xFFFFFF
        );

        super.render(context, mouseX, mouseY, delta);
    }
}
