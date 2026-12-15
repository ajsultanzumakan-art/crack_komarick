package art.ajsultanzumakan.crack_komarick;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class VisualMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 220;

    public VisualMenuScreen() {
        super(Text.literal("crack_komarick — визуальные функции"));
    }

    @Override
    protected void init() {
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = this.height / 2 - 70;
        addToggle(x, y, "Ватермарк", () -> CrackKomarickClient.SETTINGS.watermark,
                value -> CrackKomarickClient.SETTINGS.watermark = value);
        addToggle(x, y + 25, "Счётчик ФПС", () -> CrackKomarickClient.SETTINGS.fps,
                value -> CrackKomarickClient.SETTINGS.fps = value);
        addToggle(x, y + 50, "Координаты", () -> CrackKomarickClient.SETTINGS.coordinates,
                value -> CrackKomarickClient.SETTINGS.coordinates = value);
        addToggle(x, y + 75, "Направление", () -> CrackKomarickClient.SETTINGS.direction,
                value -> CrackKomarickClient.SETTINGS.direction = value);
        addToggle(x, y + 100, "Часы", () -> CrackKomarickClient.SETTINGS.clock,
                value -> CrackKomarickClient.SETTINGS.clock = value);
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(x, y + 132, PANEL_WIDTH, 20).build());
    }

    private void addToggle(int x, int y, String name,
                           java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter) {
        boolean enabled = getter.getAsBoolean();
        addDrawableChild(ButtonWidget.builder(label(name, enabled), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(label(name, next));
        }).dimensions(x, y, PANEL_WIDTH, 20).build());
    }

    private Text label(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
                "crack_komarick", width / 2, height / 2 - 94, 0xFF8BE9FD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
