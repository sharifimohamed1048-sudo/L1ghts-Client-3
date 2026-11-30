package dev.l1ghts.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.l1ghts.client.ui.L1ghtsMainScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import dev.l1ghts.client.capture.ScreenDumper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Phase 1: Grundgeruest. Registriert den Hotkey (Standard: Right Shift; ab 26.3 SDL statt GLFW, daher Lookup per Tastenname)
 * und oeffnet den Hauptscreen. Rein passiv, keine Serveraktionen.
 * UNGETESTET gegen 26.x - Klassen-/Paketnamen bei Kompilierfehlern anhand
 * des Fabric-Beispielmods und der Fabric-API-26.1-Portierungsanleitung anpassen.
 */
public class L1ghtsClient implements ClientModInitializer {
    public static final String MOD_ID = "l1ghts";
    public static final Logger LOG = LoggerFactory.getLogger("L1ghts");

    private static KeyMapping openUi;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openUi = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.l1ghts.open_ui", InputConstants.Type.KEYSYM,
                InputConstants.getKey("key.keyboard.right.shift").getValue(), category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ScreenDumper.tick(mc);
            while (openUi.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new L1ghtsMainScreen());
                }
            }
        });
        LOG.info("L1ghts Client (Phase 1) geladen.");
    }

    public static KeyMapping openUiKey() { return openUi; }
}
