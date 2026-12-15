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
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class CrackKomarickClient implements ClientModInitializer {
    public static final String MOD_ID = "crack_komarick";
    public static final VisualSettings SETTINGS = new VisualSettings();
    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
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
            drawLine(context, client, "crack_komarick", y, 0xFF8BE9FD);
            y += 12;
        }
        if (SETTINGS.fps) {
            drawLine(context, client, "ФПС: " + client.getCurrentFps(), y, 0xFFFFFFFF);
            y += 12;
        }
        if (SETTINGS.coordinates) {
            var pos = client.player.getBlockPos();
            drawLine(context, client,
                    "Координаты: " + pos.getX() + " " + pos.getY() + " " + pos.getZ(),
                    y, 0xFFFFFFFF);
            y += 12;
        }
        if (SETTINGS.direction) {
            drawLine(context, client,
                    "Направление: " + client.player.getHorizontalFacing().asString(),
                    y, 0xFFFFFFFF);
            y += 12;
        }
        if (SETTINGS.clock) {
            drawLine(context, client, "Время: " + LocalTime.now().format(CLOCK_FORMAT),
                    y, 0xFFFFD479);
            y += 12;
        }
        if (SETTINGS.ping) {
            var handler = client.getNetworkHandler();
            var entry = handler == null ? null : handler.getPlayerListEntry(client.player.getUuid());
            String pingText = entry == null ? "Пинг: —" : "Пинг: " + entry.getLatency() + " мс";
            drawLine(context, client, pingText, y, 0xFF9DFFB0);
            y += 12;
        }
        if (SETTINGS.biome) {
            String biomeName = client.world.getBiome(client.player.getBlockPos())
                    .getKey()
                    .map(key -> key.getValue().toString())
                    .orElse("неизвестно");
            drawLine(context, client, "Биом: " + biomeName, y, 0xFFB6E3A8);
            y += 12;
        }
        if (SETTINGS.dimension) {
            String dimensionName = client.world.getRegistryKey().getValue().toString();
            drawLine(context, client, "Мир: " + dimensionName, y, 0xFFC9B6FF);
            y += 12;
        }
        if (SETTINGS.armor) {
            StringBuilder armorText = new StringBuilder("Броня: ");
            boolean hasArmor = false;
            hasArmor = appendArmor(armorText, client.player.getEquippedStack(EquipmentSlot.HEAD), hasArmor);
            hasArmor = appendArmor(armorText, client.player.getEquippedStack(EquipmentSlot.CHEST), hasArmor);
            hasArmor = appendArmor(armorText, client.player.getEquippedStack(EquipmentSlot.LEGS), hasArmor);
            hasArmor = appendArmor(armorText, client.player.getEquippedStack(EquipmentSlot.FEET), hasArmor);
            if (!hasArmor) armorText.append("нет");
            drawLine(context, client, armorText.toString(), y, 0xFFFFC6A5);
        }

        if (SETTINGS.customCrosshair) {
            int centerX = context.getScaledWindowWidth() / 2;
            int centerY = context.getScaledWindowHeight() / 2;
            int color = 0xFF8BE9FD;
            context.fill(centerX - 1, centerY - 5, centerX + 2, centerY + 6, color);
            context.fill(centerX - 5, centerY - 1, centerX + 6, centerY + 2, color);
        }
    }

    private static boolean appendArmor(StringBuilder text, ItemStack stack, boolean hasArmor) {
        if (stack.isEmpty()) return hasArmor;
        if (hasArmor) text.append(" | ");
        int max = stack.getMaxDamage();
        int remaining = max <= 0 ? 100 : (max - stack.getDamage()) * 100 / max;
        text.append(stack.getName().getString()).append(" ").append(remaining).append("%");
        return true;
    }

    private static void drawLine(DrawContext context, MinecraftClient client,
                                 String message, int y, int color) {
        context.drawTextWithShadow(client.textRenderer, Text.literal(message), 8, y, color);
    }
}
