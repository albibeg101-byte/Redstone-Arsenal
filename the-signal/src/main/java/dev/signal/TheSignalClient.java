package dev.signal;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.MathHelper;
import java.util.Random;

public class TheSignalClient implements ClientModInitializer {
    private static final Random RANDOM = new Random();
    private static int ticks = 0, eventTicks = 0, overlayTicks = 0, phase = 0;
    private static String message = "";
    private static float staticLevel = 0.0f;

    private static final String[] TRANSMISSIONS = {
        "СТАНЦИЯ 04: НЕ ОТВЕЧАЙТЕ НА СТУК",
        "ЕСЛИ ВЫ ВИДИТЕ ЕГО — НЕ СМОТРИТЕ В ГЛАЗА",
        "ЭТОТ МИР НЕ ДОЛЖЕН БЫЛ ЗАГРУЗИТЬСЯ",
        "ПРЕРЫВАНИЕ СИГНАЛА...",
        "ВАШЕ ИМЯ УЖЕ ЗАПИСАНО",
        "ПОЖАЛУЙСТА, ОСТАВАЙТЕСЬ ВНУТРИ"
    };

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) { ticks = 0; return; }
            ticks++;
            if (eventTicks > 0) eventTicks--;
            if (overlayTicks > 0) overlayTicks--;
            staticLevel = Math.max(0, staticLevel - 0.012f);

            // Rare, unpredictable broadcasts; no gameplay damage or forced movement.
            if (ticks % 20 == 0 && RANDOM.nextInt(100) < 2 && overlayTicks == 0) {
                message = TRANSMISSIONS[RANDOM.nextInt(TRANSMISSIONS.length)];
                overlayTicks = 100;
                staticLevel = 0.85f;
                phase++;
                client.player.sendMessage(new LiteralText("§4[СИГНАЛ] §7" + message), true);
            }
            if (ticks % 20 == 0 && RANDOM.nextInt(180) == 0) {
                eventTicks = 50;
                staticLevel = 1.0f;
            }
        });

        HudRenderCallback.EVENT.register((matrices, tickDelta) -> render(matrices));
    }

    private static void render(MatrixStack matrices) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (overlayTicks <= 0 && staticLevel < 0.05f) return;
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int alpha = MathHelper.clamp((int)(staticLevel * 48), 0, 48);
        if (alpha > 0) mc.fill(0, 0, w, h, (alpha << 24) | 0xB8B8B8);
        if (overlayTicks > 0) {
            int fade = Math.min(255, overlayTicks * 5);
            mc.textRenderer.drawWithShadow(matrices, "NO SIGNAL", w / 2f - 35, h / 2f - 18,
                    (fade << 24) | 0xCC2222);
            mc.textRenderer.drawWithShadow(matrices, "CHANNEL 04  //  UNKNOWN SOURCE",
                    w / 2f - 76, h / 2f + 2, (fade << 24) | 0xD0D0D0);
        }
    }
}
