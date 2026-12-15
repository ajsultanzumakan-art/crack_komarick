package art.ajsultanzumakan.crack_komarick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class CrackKomarickClient implements ClientModInitializer {
    public static final String MOD_ID = "crack_komarick";
    public static final VisualSettings SETTINGS = new VisualSettings();
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crack_komarick.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new VisualMenuScreen());
            }
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "visual_hud"),
                CrackKomarickClient::renderHud
        );
    }

    private static void renderHud(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        int y = 8;
        if (SETTINGS.watermark) {
            context.drawTextWithShadow(client.textRenderer, Text.literal("crack_komarick"),
                    8, y, 0xFF8BE9FD);
            y += 12;
        }
        if (SETTINGS.fps) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal("ФПС: " + client.getCurrentFps()), 8, y, 0xFFFFFFFF);
            y += 12;
        }
        if (SETTINGS.coordinates) {
            var pos = client.player.getBlockPos();
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal("Координаты: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()),
                    8, y, 0xFFFFFFFF);
            y += 12;
        }
        if (SETTINGS.direction) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal("Направление: " + client.player.getHorizontalFacing().asString()),
                    8, y, 0xFFFFFFFF);
        }
    }
}
