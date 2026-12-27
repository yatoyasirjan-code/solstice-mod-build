package com.solstice;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public class SolsticeClientClient implements ClientModInitializer {
    public static boolean particleCull = true;
    public static boolean hudOverlay = true;
    public static boolean lowEntityDetail = true;

    public static float bootAnim = 0.0f;
    private static KeyMapping openMenuKey;
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath("solstice", "main")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.solstice.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            if (bootAnim < 1.0f) {
                bootAnim = Math.min(1.0f, bootAnim + 0.04f);
            }

            while (openMenuKey.consumeClick()) {
                if (cooldown == 0 && client.player != null) {
                    if (client.screen instanceof SolsticeMenuScreen screen) {
                        screen.requestClose();
                    } else if (client.screen == null) {
                        client.setScreen(new SolsticeMenuScreen());
                    }
                    cooldown = 6;
                }
            }
        });

        HudRenderCallback.EVENT.register((GuiGraphics graphics, DeltaTracker deltaTracker) -> {
            if (!hudOverlay) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;

            float t = easeOutCubic(Math.min(1.0f, bootAnim + deltaTracker.getGameTimeDeltaPartialTick(false) * 0.04f));
            int x = 8;
            int y = 8 + (int) ((1.0f - t) * -18);
            int w = 132;
            int h = 28;

            graphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xCC8B5CF6);
            graphics.fill(x, y, x + w, y + h, 0xD812131A);
            graphics.fill(x, y + h - 3, x + (int) (w * t), y + h, 0xFFA855F7);

            graphics.drawString(mc.font, "SOLSTICE", x + 6, y + 5, 0xFFFFFFFF, false);
            graphics.drawString(mc.font, mc.getFps() + " FPS", x + 78, y + 5, 0xFFC4B5FD, false);
            graphics.drawString(
                    mc.font,
                    "P:" + (particleCull ? "ON" : "OFF") + "  E:" + (lowEntityDetail ? "ON" : "OFF"),
                    x + 6,
                    y + 16,
                    0xFF9CA3AF,
                    false
            );
        });
    }

    private static float easeOutCubic(float x) {
        return 1.0f - (float) Math.pow(1.0f - x, 3.0);
    }

    public static class SolsticeMenuScreen extends Screen {
        private float progress = 0.0f;
        private boolean closing = false;

        protected SolsticeMenuScreen() {
            super(Component.literal("Solstice Client"));
        }

        public void requestClose() {
            closing = true;
        }

        @Override
        protected void init() {
            rebuildWidgets();
        }

        private void rebuildWidgets() {
            this.clearWidgets();

            int panelW = Math.min(330, this.width - 24);
            int panelH = 206;
            int left = (this.width - panelW) / 2;
            float eased = easeOutCubic(progress);
            int top = ((this.height - panelH) / 2) + (int) ((1.0f - eased) * 24);

            int btnW = panelW - 32;
            int btnX = left + 16;

            this.addRenderableWidget(Button.builder(
                    label("Particle Cull", particleCull),
                    b -> {
                        particleCull = !particleCull;
                        b.setMessage(label("Particle Cull", particleCull));
                    }
            ).bounds(btnX, top + 50, btnW, 26).build());

            this.addRenderableWidget(Button.builder(
                    label("HUD Overlay", hudOverlay),
                    b -> {
                        hudOverlay = !hudOverlay;
                        b.setMessage(label("HUD Overlay", hudOverlay));
                    }
            ).bounds(btnX, top + 84, btnW, 26).build());

            this.addRenderableWidget(Button.builder(
                    label("Low Entity Detail", lowEntityDetail),
                    b -> {
                        lowEntityDetail = !lowEntityDetail;
                        b.setMessage(label("Low Entity Detail", lowEntityDetail));
                    }
            ).bounds(btnX, top + 118, btnW, 26).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Close"),
                    b -> requestClose()
            ).bounds(btnX, top + 158, btnW, 24).build());
        }

        private Component label(String name, boolean state) {
            return Component.literal(name + ": " + (state ? "ON" : "OFF"));
        }

        @Override
        public void tick() {
            if (!closing) {
                if (progress < 1.0f) {
                    progress = Math.min(1.0f, progress + 0.25f);
                    rebuildWidgets();
                }
            } else {
                progress = Math.max(0.0f, progress - 0.28f);
                rebuildWidgets();
                if (progress <= 0.0f) {
                    Minecraft.getInstance().setScreen(null);
                }
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            float t = easeOutCubic(Math.min(1.0f, progress + (closing ? -partialTick * 0.12f : partialTick * 0.12f)));
            t = Math.max(0.0f, Math.min(1.0f, t));

            int backdropAlpha = (int) (t * 135);
            graphics.fill(0, 0, this.width, this.height, (backdropAlpha << 24));

            int panelW = Math.min(330, this.width - 24);
            int panelH = 206;
            int left = (this.width - panelW) / 2;
            int top = ((this.height - panelH) / 2) + (int) ((1.0f - t) * 24);

            int borderColor = (Math.max(0x20, (int) (t * 0xEE)) << 24) | 0x8B5CF6;
            int headerColor = (Math.max(0x40, (int) (t * 0xFF)) << 24) | 0x1B162C;
            int bodyColor = (Math.max(0x50, (int) (t * 0xF2)) << 24) | 0x111218;

            graphics.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, borderColor);
            graphics.fill(left, top, left + panelW, top + panelH, bodyColor);
            graphics.fill(left, top, left + panelW, top + 36, headerColor);
            graphics.fill(left, top + 35, left + panelW, top + 37, 0xFFA855F7);

            // Animated loading bar inside menu
            graphics.fill(left + 16, top + 40, left + 16 + (int) ((panelW - 32) * t), top + 43, 0xFFC084FC);

            graphics.drawCenteredString(this.font, "SOLSTICE CLIENT", left + panelW / 2, top + 13, 0xFFFFFFFF);
            graphics.drawString(
                    this.font,
                    "FPS: " + Minecraft.getInstance().getFps(),
                    left + 14,
                    top + panelH - 14,
                    0xFFC4B5FD,
                    false
            );

            super.render(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
