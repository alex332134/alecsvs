package pl.autototem;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class TotemScreen extends Screen {
    private static final int SIZE = 200, ROW = 20, TOP = 26;
    private static final String[] NAMES = {"AutoTotem", "Zawsze totem", "Na elytrze", "Przy upadku",
            "Czułość (HP)", "Opóźnienie (ticki)", "Kolor", "Krycie tła %"};
    private int dragging = -1;

    public TotemScreen() {
        super(Text.literal("AutoTotem"));
    }

    private int left() { return (width - SIZE) / 2; }
    private int top() { return (height - SIZE) / 2; }

    // bez rozmycia i przyciemnienia całego ekranu
    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Config c = AutoTotemMod.config;
        int x = left(), y = top();
        int accent = 0xFF000000 | MathHelper.hsvToRgb(c.hue / 360f, 0.7f, 1f);

        ctx.fill(x, y, x + SIZE, y + SIZE, (c.alpha * 255 / 100) << 24 | 0x101020);
        ctx.drawBorder(x, y, SIZE, SIZE, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, title, x + SIZE / 2, y + 9, accent);

        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + TOP + i * ROW;
            boolean hover = inRow(mx, my, i);
            ctx.fill(x + 6, ry, x + SIZE - 6, ry + ROW - 3, hover ? 0x50FFFFFF : 0x30000000);
            ctx.drawTextWithShadow(textRenderer, NAMES[i], x + 11, ry + 5, 0xFFFFFFFF);

            if (i < 4) {
                boolean on = i == 0 ? c.enabled : i == 1 ? c.always : i == 2 ? c.elytra : c.fall;
                ctx.fill(x + SIZE - 14, ry + 3, x + SIZE - 11, ry + ROW - 6, on ? accent : 0xFF555555);
            } else {
                int value = i == 4 ? c.health : i == 5 ? c.delay : i == 6 ? c.hue : c.alpha;
                float part = i == 4 ? (value - 1) / 19f : i == 5 ? value / 20f
                        : i == 6 ? value / 360f : (value - 10) / 80f;
                String s = String.valueOf(value);
                ctx.drawTextWithShadow(textRenderer, s, x + SIZE - 11 - textRenderer.getWidth(s), ry + 5, accent);
                ctx.fill(x + 6, ry + ROW - 5, x + 6 + (int) (part * (SIZE - 12)), ry + ROW - 3, accent);
            }
        }
    }

    private boolean inRow(double mx, double my, int i) {
        int ry = top() + TOP + i * ROW;
        return mx >= left() + 6 && mx <= left() + SIZE - 6 && my >= ry && my < ry + ROW - 3;
    }

    private void slide(double mx) {
        Config c = AutoTotemMod.config;
        float p = MathHelper.clamp((float) (mx - left() - 6) / (SIZE - 12), 0f, 1f);
        if (dragging == 4) c.health = 1 + Math.round(p * 19);
        if (dragging == 5) c.delay = Math.round(p * 20);
        if (dragging == 6) c.hue = Math.round(p * 360);
        if (dragging == 7) c.alpha = 10 + Math.round(p * 80);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Config c = AutoTotemMod.config;
        for (int i = 0; button == 0 && i < NAMES.length; i++) {
            if (!inRow(mx, my, i)) continue;
            if (i == 0) c.enabled = !c.enabled;
            else if (i == 1) c.always = !c.always;
            else if (i == 2) c.elytra = !c.elytra;
            else if (i == 3) c.fall = !c.fall;
            else {
                dragging = i;
                slide(mx);
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging >= 0) slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -1;
        return true;
    }

    @Override
    public void close() {
        AutoTotemMod.config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
