package pl.autototem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AutoTotemMod implements ClientModInitializer {
    public static Config config;
    private int timer = 0;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding menu = key("Menu AutoTotem", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyBinding toggle = key("Włącz/wyłącz AutoTotem", GLFW.GLFW_KEY_K);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new TotemScreen());
            while (toggle.wasPressed() && client.player != null) {
                config.enabled = !config.enabled;
                config.save();
                client.player.sendMessage(Text.literal("AutoTotem: " + (config.enabled ? "ON" : "OFF")), true);
            }
            tick(client);
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, "AutoTotem"));
    }

    private void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null || !config.enabled) return;
        // nie ruszaj ekwipunku przy otwartej skrzyni itp.
        if (p.currentScreenHandler != p.playerScreenHandler || p.isSpectator()) return;

        boolean need = config.always
                || p.getHealth() + p.getAbsorptionAmount() <= config.health
                || (config.elytra && p.isGliding())
                || (config.fall && p.fallDistance > 10);

        if (!need || p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            timer = 0;
            return;
        }
        if (timer++ < config.delay) return;

        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int slot = i < 9 ? i + 36 : i;
                // 40 = druga ręka
                client.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
                timer = 0;
                return;
            }
        }
    }
}
