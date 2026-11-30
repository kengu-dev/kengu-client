package dev.kengu.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Kengu Client - cisty klientsky mod, meni jen vzhled GUI.
 * Gameplay zustava vanilla.
 */
public class KenguClient implements ClientModInitializer {
    public static final String MOD_ID = "kengu";

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            // Uvodni animace se spusti jen jednou, pri prvnim zobrazeni hlavniho menu.
            if (screen instanceof TitleScreen) {
                KenguIntro.startOnce();
            }

            // Po vykresleni obrazovky pridame animovanou modrou vrstvu.
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> {
                KenguGui.render(s, graphics);
                if (s instanceof TitleScreen) {
                    KenguIntro.render(s, graphics);
                }
            });
        });
    }
}
