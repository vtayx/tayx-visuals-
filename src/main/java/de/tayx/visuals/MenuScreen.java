package de.tayx.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MenuScreen extends Screen {
    private static final int WIDTH = 220;
    private static final int ROW = 22;
    private static final String[] NAMES = {"Hit Sound", "Hit Partikel", "Kill Effekt", "Cosmetic Hut", "Cosmetic Spur", "FPS Sparmodus", "FPS Boost", "Pack Mixer"};

    public MenuScreen() {
        super(Text.literal("Tayx Visuals"));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - NAMES.length * ROW) / 2;
    }

    private String value(int row) {
        return switch (row) {
            case 0 -> Config.SOUNDS[Config.sound];
            case 1 -> Config.HIT_PARTICLES[Config.hitParticle];
            case 2 -> Config.KILLS[Config.kill];
            case 3 -> Config.HATS[Config.hat];
            case 4 -> Config.TRAILS[Config.trail];
            case 5 -> Config.eco == 1 ? "An" : "Aus";
            case 6 -> Optimizer.active() ? "An" : "Aus";
            default -> "Öffnen";
        };
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        context.fill(x - 8, y - 28, x + WIDTH + 8, y + NAMES.length * ROW + 6, 0xF0080808);
        context.fill(x - 8, y - 28, x + WIDTH + 8, y - 27, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "TAYX VISUALS", width / 2, y - 18, 0xFFFFFFFF);

        for (int i = 0; i < NAMES.length; i++) {
            int rowY = y + i * ROW;
            boolean hover = mouseX >= x && mouseX < x + WIDTH && mouseY >= rowY && mouseY < rowY + ROW - 2;
            context.fill(x, rowY, x + WIDTH, rowY + ROW - 2, hover ? 0xFF2A2A2A : 0xFF151515);
            context.drawTextWithShadow(textRenderer, NAMES[i], x + 8, rowY + 6, 0xFFCCCCCC);
            String value = value(i);
            context.drawTextWithShadow(textRenderer, value, x + WIDTH - 8 - textRenderer.getWidth(value), rowY + 6,
                    value.equals("Aus") ? 0xFF666666 : 0xFFFFFFFF);
        }
    }

    // Linksklick: nächste Option, Rechtsklick: vorherige
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int row = (int) Math.floor((click.y() - top()) / ROW);
        if (click.x() < left() || click.x() >= left() + WIDTH || row < 0 || row >= NAMES.length) {
            return super.mouseClicked(click, doubled);
        }
        int step = click.button() == 1 ? -1 : 1;
        switch (row) {
            case 0 -> {
                Config.sound = Math.floorMod(Config.sound + step, Config.SOUNDS.length);
                Effects.playHitSound(client);
            }
            case 1 -> Config.hitParticle = Math.floorMod(Config.hitParticle + step, Config.HIT_PARTICLES.length);
            case 2 -> Config.kill = Math.floorMod(Config.kill + step, Config.KILLS.length);
            case 3 -> Config.hat = Math.floorMod(Config.hat + step, Config.HATS.length);
            case 4 -> Config.trail = Math.floorMod(Config.trail + step, Config.TRAILS.length);
            case 5 -> Config.eco = 1 - Config.eco;
            case 6 -> Optimizer.toggle(client);
            default -> {
                client.setScreen(new PackScreen());
                return true;
            }
        }
        Config.save();
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
