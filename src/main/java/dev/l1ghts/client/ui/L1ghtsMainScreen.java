package dev.l1ghts.client.ui;

import dev.l1ghts.client.L1ghtsClient;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Platzhalter-Screen. Sidebar/Theme folgen in Phase 7. */
public class L1ghtsMainScreen extends Screen {
    public L1ghtsMainScreen() { super(Component.literal("L1ghts Client")); }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Right Shift schliesst, solange kein Textfeld Fokus hat (Textfelder folgen spaeter).
        if (L1ghtsClient.openUiKey().matches(event) && !(getFocused() instanceof net.minecraft.client.gui.components.EditBox)) {
            onClose();
            return true;
        }
        return super.keyPressed(event); // ESC schliesst ueber Vanilla
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
