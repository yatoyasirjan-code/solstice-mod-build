package com.solstice;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SolsticeClientClient implements ClientModInitializer {
    public static boolean particleCull = true;
    public static boolean hudOverlay = true;
    public static boolean lowEntityDetail = true;

    public static float bootAnim = 0.0f;
    private static KeyBinding openMenuKey;
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.solstice.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            if (bootAnim < 1.0f) {
                bootAnim = Math.min(1.0f, bootAnim + 0.04f);
            }

            while (openMenuKey.wasPressed()) {
                if (cooldown == 0 && client.player != null) {
                    if (client.currentScreen instanceof SolsticeMenuScreen screen) {
                        screen.requestClose();
                    } else if (client.currentScreen == null) {
                        client.setScreen(new SolsticeMenuScreen());
                    }
                    cooldown = 6;
                }
            }
        });

        HudRenderCallback.EVENT.register((DrawContext context, RenderTickCounter tickCounter) -> {
            if (!hudOverlay) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            float t = easeOutCubic(Math.min(1.0f, bootAnim + tickCounter.getTickProgress(false) * 0.04f));
            int x = 8;
            int y = 8 + (int) ((1.0f - t) * -18);
            int w = 136;
            int h = 28;

            context.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xCC8B5CF6);
            context.fill(x, y, x + w, y + h, 0xD812131A);
            context.fill(x, y + h - 3, x + (int) (w * t), y + h, 0xFFA855F7);

            context.drawText(mc.textRenderer, Text.literal("SOLSTICE"), x + 6, y + 5, 0xFFFFFFFF, false);
            context.drawText(mc.textRenderer, Text.literal(mc.getCurrentFps() + " FPS"), x + 80, y + 5, 0xFFC4B5FD, false);
            context.drawText(
                    mc.textRenderer,
                    Text.literal("P:" + (particleCull ? "ON" : "OFF") + "  E:" + (lowEntityDetail ? "ON" : "OFF")),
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
            super(Text.literal("Solstice Client"));
        }

        public void requestClose() {
            closing = true;
        }

        @Override
        protected void init() {
            rebuildWidgets();
        }

        private void rebuildWidgets() {
            this.clearChildren();

            int panelW = Math.min(330, this.width - 24);
            int panelH = 206;
            int left = (this.width - panelW) / 2;
            float eased = easeOutCubic(progress);
            int top = ((this.height - panelH) / 2) + (int) ((1.0f - eased) * 24);

            int btnW = panelW - 32;
            int btnX = left + 16;

            this.addDrawableChild(ButtonWidget.builder(
                    label("Particle Cull", particleCull),
                    b -> {
                        particleCull = !particleCull;
                        b.setMessage(label("Particle Cull", particleCull));
                    }
            ).dimensions(btnX, top + 50, btnW, 26).build());

            this.addDrawableChild(ButtonWidget.builder(
                    label("HUD Overlay", hudOverlay),
                    b -> {
                        hudOverlay = !hudOverlay;
                        b.setMessage(label("HUD Overlay", hudOverlay));
                    }
            ).dimensions(btnX, top + 84, btnW, 26).build());

            this.addDrawableChild(ButtonWidget.builder(
                    label("Low Entity Detail", lowEntityDetail),
                    b -> {
                        lowEntityDetail = !lowEntityDetail;
                        b.setMessage(label("Low Entity Detail", lowEntityDetail));
                    }
            ).dimensions(btnX, top + 118, btnW, 26).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Close"),
                    b -> requestClose()
            ).dimensions(btnX, top + 158, btnW, 24).build());
        }

        private Text label(String name, boolean state) {
            return Text.literal(name + ": " + (state ? "ON" : "OFF"));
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
                    MinecraftClient.getInstance().setScreen(null);
                }
            }
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            float t = easeOutCubic(Math.min(1.0f, progress + (closing ? -delta * 0.12f : delta * 0.12f)));
            t = Math.max(0.0f, Math.min(1.0f, t));

            int backdropAlpha = (int) (t * 135);
            context.fill(0, 0, this.width, this.height, (backdropAlpha << 24));

            int panelW = Math.min(330, this.width - 24);
            int panelH = 206;
            int left = (this.width - panelW) / 2;
            int top = ((this.height - panelH) / 2) + (int) ((1.0f - t) * 24);

            int borderColor = (Math.max(0x20, (int) (t * 0xEE)) << 24) | 0x8B5CF6;
            int headerColor = (Math.max(0x40, (int) (t * 0xFF)) << 24) | 0x1B162C;
            int bodyColor = (Math.max(0x50, (int) (t * 0xF2)) << 24) | 0x111218;

            context.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, borderColor);
            context.fill(left, top, left + panelW, top + panelH, bodyColor);
            context.fill(left, top, left + panelW, top + 36, headerColor);
            context.fill(left, top + 35, left + panelW, top + 37, 0xFFA855F7);

            context.fill(left + 16, top + 40, left + 16 + (int) ((panelW - 32) * t), top + 43, 0xFFC084FC);

            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("SOLSTICE CLIENT"), left + panelW / 2, top + 13, 0xFFFFFFFF);
            context.drawText(
                    this.textRenderer,
                    Text.literal("FPS: " + MinecraftClient.getInstance().getCurrentFps()),
                    left + 14,
                    top + panelH - 14,
                    0xFFC4B5FD,
                    false
            );

            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
