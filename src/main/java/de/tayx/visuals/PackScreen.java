package de.tayx.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public final class PackScreen extends Screen {
    private static final int WIDTH = 260;
    private static final int ROW = 19;
    private final int[] selected = new int[PackMixer.CATEGORIES.length]; // 0 = Aus
    private List<String> packs = List.of();
    private String status = "Kategorie anklicken und Pack wählen";

    public PackScreen() {
        super(Text.literal("Tayx Pack Mixer"));
    }

    @Override
    protected void init() {
        packs = PackMixer.scan();
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] > packs.size()) selected[i] = 0;
        }
        if (packs.isEmpty()) status = "Keine Packs im Ordner resourcepacks gefunden";
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - (PackMixer.CATEGORIES.length + 1) * ROW) / 2;
    }

    private void row(DrawContext context, int index, String name, String value, int mouseX, int mouseY) {
        int x = left();
        int y = top() + index * ROW;
        boolean hover = mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + ROW - 2;
        context.fill(x, y, x + WIDTH, y + ROW - 2, hover ? 0xFF2A2A2A : 0xFF151515);
        context.drawTextWithShadow(textRenderer, name, x + 6, y + 5, 0xFFCCCCCC);
        String shown = textRenderer.getWidth(value) > 160 ? textRenderer.trimToWidth(value, 154) + "..." : value;
        context.drawTextWithShadow(textRenderer, shown, x + WIDTH - 6 - textRenderer.getWidth(shown), y + 5, 0xFFFFFFFF);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF0000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "TAYX PACK MIXER", width / 2, top() - 14, 0xFFFFFFFF);
        int count = PackMixer.CATEGORIES.length;
        for (int i = 0; i < count; i++) {
            row(context, i, PackMixer.CATEGORIES[i], selected[i] == 0 ? "Aus" : packs.get(selected[i] - 1), mouseX, mouseY);
        }
        row(context, count, "PACK ERSTELLEN", ">", mouseX, mouseY);
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, top() + (count + 1) * ROW + 2, 0xFF999999);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int row = (int) Math.floor((click.y() - top()) / ROW);
        int count = PackMixer.CATEGORIES.length;
        if (click.x() < left() || click.x() >= left() + WIDTH || row < 0 || row > count) {
            return super.mouseClicked(click, doubled);
        }
        if (row == count) {
            String[] choice = new String[count];
            for (int i = 0; i < count; i++) {
                if (selected[i] > 0) choice[i] = packs.get(selected[i] - 1);
            }
            status = PackMixer.build(choice);
        } else {
            selected[row] = Math.floorMod(selected[row] + (click.button() == 1 ? -1 : 1), packs.size() + 1);
        }
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
