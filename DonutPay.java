package pl.donutpay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tylko czyta komunikaty serwera. Niczego nie wysyła. */
public class DonutPay implements ClientModInitializer {
    // Zakotwiczone, żeby zwykła wiadomość gracza nie udawała wpłaty.
    private static final Pattern PAID = Pattern.compile(
            "^(\\.?\\w{1,16}) paid you \\$([\\d,]+(?:\\.\\d+)?)([KMBT]?)\\.?$", Pattern.CASE_INSENSITIVE);

    @Override
    public void onInitializeClient() {
        Store.load();
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutpay.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.donutpay"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new MenuScreen());
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) handle(message.getString().strip());
        });
    }

    private static void handle(String line) {
        Matcher m = PAID.matcher(line);
        if (!m.matches()) return;
        double amount = Double.parseDouble(m.group(2).replace(",", ""));
        amount *= switch (m.group(3).toUpperCase()) {
            case "K" -> 1e3;
            case "M" -> 1e6;
            case "B" -> 1e9;
            case "T" -> 1e12;
            default -> 1;
        };
        Store.add(m.group(1), amount);

        MinecraftClient client = MinecraftClient.getInstance();
        boolean big = amount >= Store.bigFrom;
        if (Store.toasts) {
            SystemToast.add(client.getToastManager(), SystemToast.Type.PERIODIC_NOTIFICATION,
                    Text.literal(big ? "§6§lDUŻA WPŁATA!" : "§aNowa wpłata"),
                    Text.literal(m.group(1) + ": $" + Store.format(amount)));
        }
        if (Store.sounds && client.player != null) {
            client.player.playSound(big ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE
                    : SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
        }
    }
}
