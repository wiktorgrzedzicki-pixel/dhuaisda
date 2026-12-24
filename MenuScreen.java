package pl.donutpay;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private boolean showTop = false;
    private int scroll = 0;

    public MenuScreen() { super(Text.literal("DonutPay")); }

    @Override
    protected void init() {
        int x = width / 2 - 154, y = height - 28;
        button("Historia", x, 36, () -> { showTop = false; scroll = 0; });
        button("Top wpłacający", x + 104, 36, () -> { showTop = true; scroll = 0; });
        button("Zeruj sesję", x + 208, 36, () -> { Store.session = 0; Store.sessionCount = 0; });
        button("Dźwięk: " + onOff(Store.sounds), x, y, () -> { Store.sounds = !Store.sounds; clearAndInit(); });
        button("Powiadomienia: " + onOff(Store.toasts), x + 104, y, () -> { Store.toasts = !Store.toasts; clearAndInit(); });
        button("Duża od: $" + Store.format(Store.bigFrom), x + 208, y, () -> {
            Store.bigFrom = Store.bigFrom >= 1e8 ? 1e5 : Store.bigFrom * 10;
            clearAndInit();
        });
    }

    private static String onOff(boolean b) { return b ? "TAK" : "NIE"; }

    private void button(String label, int x, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, 100, 20).build());
    }

    private List<String> rows() {
        List<String> rows = new ArrayList<>();
        if (showTop) {
            Store.top().forEach((player, sum) ->
                    rows.add("§e" + (rows.size() + 1) + ". §f" + player + "  §a$" + Store.format(sum)));
        } else {
            for (Store.Payment p : Store.history)
                rows.add("§7" + p.time() + "  §f" + p.player() + "  §a$" + Store.format(p.amount()));
        }
        return rows;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§6§lDonutPay", width / 2, 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "Sesja: §a$" + Store.format(Store.session) + " §f(" + Store.sessionCount + " wpłat)",
                width / 2, 23, 0xFFFFFF);
        List<String> rows = rows();
        int visible = Math.max(1, (height - 100) / 12);
        scroll = Math.max(0, Math.min(scroll, rows.size() - visible));
        context.fill(width / 2 - 154, 60, width / 2 + 154, height - 34, 0x90000000);
        if (rows.isEmpty())
            context.drawCenteredTextWithShadow(textRenderer, "§7Brak wpłat", width / 2, 70, 0xFFFFFF);
        for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++)
            context.drawTextWithShadow(textRenderer, rows.get(i), width / 2 - 146, 64 + (i - scroll) * 12, 0xFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 3;
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
